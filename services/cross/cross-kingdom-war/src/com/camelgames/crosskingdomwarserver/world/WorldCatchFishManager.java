package com.camelgames.crosskingdomwarserver.world;

import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 参考Valley的联盟锁
 * com.camelgames.doomsdayserver.world.WorldAllianceLockManager
 * 
 * @author liming
 * @date   2022-06-15 18:19
 */
public class WorldCatchFishManager extends WorldEntityProcessor<WorldCatchFish> {

    public static WorldCatchFishManager instance;
    
    public WorldCatchFishManager() {
        instance = this;
    }

    private Map<Long, ReentrantLock> lockMap = new ConcurrentHashMap<>();
    private Map<Long, WorldCatchFish> entityMap = new ConcurrentHashMap<>();
    
    @Override
    protected WorldCatchFish get(long id) {
        return entityMap.get(id);
    }

    @Override
    protected void add(WorldCatchFish t) {
        entityMap.put(t.getId(), t);
    }

    @Override
    protected void update(WorldCatchFish t) {
        t.getSource().copyFrom(t);
    }

    @Override
    protected void delete(WorldCatchFish t) {
        entityMap.remove(t.getId());
    }
    
    public WorldCatchFish getWorldCatchFishRead(long id) {
        return getWorldCatchFish(id, true);
    }
    
    public WorldCatchFish getWorldCatchFishWrite(long id) {
        return getWorldCatchFish(id, false);
    }
    
    private WorldCatchFish getWorldCatchFish(long id, boolean readOnly) {
        WorldCatchFish entity = WorldEntityManager.instance.getEntity(WorldCatchFish.class, id);
        if (entity == null) {
            entity = new WorldCatchFish();
            entity.setId(id);
            entity.create();
            if (!readOnly) {
                entity.lock();
            }
            return entity;
        }
        return entity.begin(readOnly);
    }
    
    public void lockCatchFishUser(long id) {
        getWorldCatchFishWrite(id);
    }
    
    public void lockCatchFishUsers(Long...ids) {
        Arrays.sort(ids);
        for (long id : ids) {
            lockCatchFishUser(id);
        }
    }
    
    protected ReentrantLock getLock(long id) {
        if (lockMap.containsKey(id)) {
            return lockMap.get(id);
        } else {
            synchronized (this) {
                ReentrantLock lock = lockMap.get(id);
                if (lock == null) {
                    lock = new ReentrantLock(true);
                    lockMap.put(id, lock);
                }
                return lock;
            }
        }
    }

}
