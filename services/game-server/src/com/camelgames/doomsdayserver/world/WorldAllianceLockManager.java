package com.camelgames.doomsdayserver.world;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

public class WorldAllianceLockManager extends WorldEntityProcessor<WorldAllianceLock> {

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

    public static WorldAllianceLockManager getInstance() {
        return WorldEntityManager.instance.getProcessor(WorldAllianceLock.class);
    }

    public void lockAlliance(long id) {
        this.getWorldAllianceLockWrite(id);
    }

    ReentrantLock getLock(long id) {//这里可能有内存泄漏，只不过从这个类的使用场景上看，问题应该不大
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
