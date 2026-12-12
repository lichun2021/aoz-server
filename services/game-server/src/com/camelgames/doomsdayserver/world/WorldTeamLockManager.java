package com.camelgames.doomsdayserver.world;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

public class WorldTeamLockManager extends WorldEntityProcessor<WorldTeamLock> {

    ConcurrentHashMap<Long, ReentrantLock> lockMap = new ConcurrentHashMap<>();
    ConcurrentHashMap<Long, WorldTeamLock> entityMap = new ConcurrentHashMap<>();

    @Override
    protected WorldTeamLock get(long id) {
        return entityMap.get(id);
    }

    @Override
    protected void add(WorldTeamLock entity) {
        entityMap.put(entity.getId(), entity);
    }

    @Override
    protected void update(WorldTeamLock entity) {
        entity.getSource().copyFrom(entity);
    }

    @Override
    protected void delete(WorldTeamLock entity) {
        entityMap.remove(entity.getId());
    }

    private WorldTeamLock getWorldTeamLock(long id, boolean readOnly) {
        WorldTeamLock entity = WorldEntityManager.instance.getEntity(WorldTeamLock.class, id);
        if (entity == null) {
            entity = new WorldTeamLock();
            entity.setId(id);
            entity.create();
            if (!readOnly) {
                entity.lock();
            }
            return entity;
        }
        return entity.begin(readOnly);
    }

    public WorldTeamLock getWorldTeamLockRead(long id) {
        return getWorldTeamLock(id, true);
    }

    public WorldTeamLock getWorldTeamLockWrite(long id) {
        return getWorldTeamLock(id, false);
    }

    public static WorldTeamLockManager getInstance() {
        return WorldEntityManager.instance.getProcessor(WorldTeamLock.class);
    }

    public void lockTeam(long id) {
        this.getWorldTeamLockWrite(id);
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
