package com.camelgames.valleywarserver.world;

import java.util.Arrays;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;



public class WorldAllianceLockManager extends WorldEntityProcessor<WorldAllianceLock> {

    public static WorldAllianceLockManager instance = null;
    
    public WorldAllianceLockManager() {
        instance = this;
    }
    
    ConcurrentHashMap<Long, ReentrantLock> lockMap = new ConcurrentHashMap<Long, ReentrantLock>();
    ConcurrentHashMap<Long, WorldAllianceLock> entityMap = new ConcurrentHashMap<Long, WorldAllianceLock>();
    
    @Override
    protected WorldAllianceLock get(long id) {
        return entityMap.get(id);
    }

    @Override
    protected void add(WorldAllianceLock entity) {
        entityMap.put(entity.getId(), entity);
    }

    @Override
    protected void update(WorldAllianceLock entity) {
        entity.getSource().copyFrom(entity);
    }

    @Override
    protected void delete(WorldAllianceLock entity) {
        entityMap.remove(entity.getId());
    }
    
    private WorldAllianceLock getWorldAllianceLock(long id, boolean readOnly) {
        WorldAllianceLock entity = WorldEntityManager.instance.getEntity(WorldAllianceLock.class, id);
        if (entity == null) {
            entity = new WorldAllianceLock();
            entity.setId(id);
            entity.create();
            if (!readOnly) {
                entity.lock();
            }
            return entity;
        }
        return entity.begin(readOnly);
    }

    public WorldAllianceLock getWorldAllianceLockRead(long id) {
        return getWorldAllianceLock(id, true);
    }

    public WorldAllianceLock getWorldAllianceLockWrite(long id) {
        return getWorldAllianceLock(id, false);
    }

    public void lockAlliance(long id) {
        this.getWorldAllianceLockWrite(id);
    }
    
    public void lockAlliances(Long... ids) {
        Arrays.sort(ids);
        for (long id : ids) {
            lockAlliance(id);
        }
    }

    ReentrantLock getLock(long id) {
        if (lockMap.containsKey(id)) {
            return lockMap.get(id);
        } else {
            synchronized (this) {
                ReentrantLock lock = this.lockMap.get(id);
                if (lock == null) {
                    lock = new ReentrantLock(true);
                    lockMap.put(id, lock);
                }
                return lock;
            }
        }
    }

}
