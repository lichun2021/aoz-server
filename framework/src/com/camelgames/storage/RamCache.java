package com.camelgames.storage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.SortedMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import com.camelgames.thread.NamedThreadFactory;

/**
 * ram implementation of Cache, store the objects into ram
 * 
 */
public class RamCache implements Cache {
    Long defaultxLifeTime = 900000L;
    int maxCapacity = 1000000;
    int initialCapacity = 20000;
    Map<String, CacheItem> dataMap;
    ConcurrentNavigableMap<Long, List<String>> expiredMap;
    boolean exit;
    static long SleepInterval = 15000L;
    ScheduledExecutorService executor;

    private final static class CacheItem {
        long hitPoint;
        long lastCachedTime;
        Object value;
    }

    public void init(String threadpoolname) {
        dataMap = new ConcurrentHashMap<String, CacheItem>(initialCapacity);
        expiredMap = new ConcurrentSkipListMap<Long, List<String>>();
        executor = Executors.newSingleThreadScheduledExecutor(new NamedThreadFactory("ramcache_" + threadpoolname));
        executor.scheduleWithFixedDelay(new Runnable() {
            public void run() {

                Date now = new Date();
                SortedMap<Long, List<String>> expiredItems = expiredMap.headMap(now.getTime());

                Iterator<Entry<Long, List<String>>> iterator = expiredItems.entrySet().iterator();
                while (iterator.hasNext()) {
                    try {
                        Entry<Long, List<String>> e = iterator.next();
                        for (String key : e.getValue()) {
                            remove(key);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                expiredItems.clear();

            }

        }, 0, RamCache.SleepInterval, TimeUnit.MILLISECONDS);
    }

    public RamCache() {
        init("default");
    }

    public RamCache(String threadpoolname) {
        init(threadpoolname);
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    public void setMaxCapacity(int maxCapacity) {
        this.maxCapacity = maxCapacity;
    }

    public int getInitialCapacity() {
        return initialCapacity;
    }

    public void setInitialCapacity(int initialCapacity) {
        this.initialCapacity = initialCapacity;
    }

    /**
     * get default time of life
     * 
     * @return
     */
    public Long getDefaultxLifeTime() {
        return defaultxLifeTime;
    }

    /**
     * set default time of life
     * 
     * @param defaultxLifeTime
     */
    public void setDefaultxLifeTime(Long defaultxLifeTime) {
        this.defaultxLifeTime = defaultxLifeTime;
    }

    @Override
    public Object get(String key) {
        return get(key, true);
    }

    /**
     */
    @Override
    public Object get(String key, boolean refreshHitPoint) {
        if (key == null)
            return null;
        CacheItem item = dataMap.get(key);
        if (item == null) {
            return null;
        }
        if (refreshHitPoint) {
            Long newCachedTime = item.hitPoint == -1 ? Long.MAX_VALUE : System.currentTimeMillis() + item.hitPoint;
            long lastCachedTime = item.lastCachedTime;
            item.lastCachedTime = newCachedTime;
            List<String> keyList = null;
            synchronized (expiredMap) {
                keyList = expiredMap.get(lastCachedTime);
                if (keyList != null) {
                    keyList.remove(key);
                    if (keyList.size() == 0) {
                        expiredMap.remove(lastCachedTime);
                    }
                }
            }
            keyList = expiredMap.get(newCachedTime);
            if (keyList == null) {
                keyList = Collections.synchronizedList(new ArrayList<String>());
                expiredMap.put(newCachedTime, keyList);
            }
            keyList.add(key);
        }

        return item.value;

    }

    @Override
    public Object set(String key, Object value) {
        return set(key, value, defaultxLifeTime);
    }

    public Object set(String key, Object val, long hitPoint) {
        Date expiredtime = new Date(hitPoint == -1 ? Long.MAX_VALUE : System.currentTimeMillis() + hitPoint);
        if (val == null) {
            remove(key);
            return null;
        }
        CacheItem newItem = new CacheItem();
        newItem.hitPoint = hitPoint;
        newItem.value = val;
        newItem.lastCachedTime = expiredtime.getTime();
        CacheItem oldItem = dataMap.put(key, newItem);
        if (oldItem == null && dataMap.size() > this.maxCapacity) {
            List<String> keyList = expiredMap.remove(expiredMap.lastKey());
            for (String k : keyList) {
                remove(k);
            }
        }
        List<String> keyList = expiredMap.get(expiredtime.getTime());
        if (keyList == null) {
            keyList = Collections.synchronizedList(new ArrayList<String>());
            expiredMap.put(expiredtime.getTime(), keyList);
        }
        keyList.add(key);
        if (oldItem != null) {
            synchronized (expiredMap) {
                List<String> keyList1 = expiredMap.get(oldItem.lastCachedTime);
                if (keyList1 != null) {
                    keyList1.remove(key);
                    if (keyList1.size() == 0) {
                        expiredMap.remove(oldItem.lastCachedTime);
                    }
                }
            }
        }
        return oldItem == null ? null : oldItem.value;
    }

    public void merge(String key, Map mergeMap) {
        CacheItem value = dataMap.get(key);
        if (value == null) {
            set(key, mergeMap);
            return;
        }
        synchronized (value) {
            Map basemap = (Map) value.value;
            basemap.putAll(mergeMap);
        }
        return;
    }

    public void merge(String key, List mergeList) {
        CacheItem value = dataMap.get(key);
        if (value == null) {
            set(key, mergeList);
            return;
        }
        synchronized (value) {
            List baseList = (List) value.value;
            baseList.addAll(mergeList);
            HashSet set = new HashSet(baseList);
            value.value = new ArrayList(set);
        }
        return;
    }

    @Override
    public Object remove(String s) {
        if (s == null) {
            return null;
        }
        CacheItem obj = dataMap.remove(s);
        return obj;
    }

    public void invalidCache() {
        exit = true;
        dataMap.clear();
        expiredMap.clear();
    }

}
