package com.camelgames.doomsdayserver.world;

import java.util.concurrent.locks.ReentrantLock;

/**
 * 联盟级别的锁，用于联盟的一些锁处理，注意使用范围，在一个事务处理中不要混用锁
 * 
 * @author ocean
 *
 */
public class WorldAllianceLock extends WorldEntity {

    public WorldAllianceLock() {
    }

    @Override
    protected WorldEntity copyTo() {
        WorldAllianceLock obj = new WorldAllianceLock();
        obj.copyFrom(this);
        return obj;
    }

    @Override
    protected void copyFrom(WorldEntity entity) {
        WorldAllianceLock obj = (WorldAllianceLock) entity;
        this.id = obj.id;
    }

    @Override
    protected ReentrantLock getLock() {
        return WorldAllianceLockManager.getInstance().getLock(this.id);
    }
}
