package com.camelgames.doomsdayserver.utils;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.mina.util.ConcurrentHashSet;

import com.google.common.collect.Sets;

public class MultiKVMap<K, V> {

    public static <K, V> MultiKVMap<K, V> of() {
        return new MultiKVMap<K, V>();
    }

    private ConcurrentHashMap<K, ConcurrentHashSet<V>> KeyValueMap = new ConcurrentHashMap<K, ConcurrentHashSet<V>>();

    private ConcurrentHashMap<V, ConcurrentHashSet<K>> ValueKeyMap = new ConcurrentHashMap<V, ConcurrentHashSet<K>>();

    public synchronized void addKeyValue(K k, V v) {
        ConcurrentHashSet<V> values = KeyValueMap.get(k);
        if (values == null) {
            values = new ConcurrentHashSet<V>();
            KeyValueMap.put(k, values);
        }
        values.add(v);

        ConcurrentHashSet<K> keys = ValueKeyMap.get(v);
        if (keys == null) {
            keys = new ConcurrentHashSet<K>();
            ValueKeyMap.put(v, keys);
        }
        keys.add(k);
    }

    public synchronized void removeKey(K k) {
        ConcurrentHashSet<V> values = KeyValueMap.get(k);
        if (values != null) {
            for (V v : values) {
                ConcurrentHashSet<K> keys = ValueKeyMap.get(v);
                if (keys != null) {
                    keys.remove(k);
                }
            }
        }

        KeyValueMap.remove(k);
    }

    public synchronized void removeValue(V v) {
        ConcurrentHashSet<K> keys = ValueKeyMap.get(v);
        if (keys != null) {
            for (K k : keys) {
                ConcurrentHashSet<V> values = KeyValueMap.get(k);
                if (values != null) {
                    values.remove(v);
                }
            }
        }

        ValueKeyMap.remove(v);
    }

    public Set<K> keys() {
        return Sets.newHashSet(KeyValueMap.keySet());
    }

    public Set<K> keys(V v) {
        Set<K> sets = Sets.newHashSet();
        if (ValueKeyMap.containsKey(v)) {
            return Sets.newHashSet(ValueKeyMap.get(v));
        }
        return sets;
    }

    public Set<V> values() {
        return Sets.newHashSet(ValueKeyMap.keySet());
    }

    public Set<V> values(K k) {
        Set<V> sets = Sets.newHashSet();
        if (KeyValueMap.containsKey(k)) {
            return Sets.newHashSet(KeyValueMap.get(k));
        }
        return sets;
    }

    public void clear() {
        this.KeyValueMap.clear();
        this.ValueKeyMap.clear();
    }

}
