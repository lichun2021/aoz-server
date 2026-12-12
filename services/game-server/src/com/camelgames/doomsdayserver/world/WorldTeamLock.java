package com.camelgames.doomsdayserver.world;

import java.util.concurrent.locks.ReentrantLock;

/**
 * 联盟级别的锁，用于联盟的一些锁处理，注意使用范围，在一个事务处理中不要混用锁
 *
 * @author ocean
 */
public class WorldTeamLock extends WorldEntity {

    public WorldTeamLock() {
    }

    @Override
    protected WorldEntity copyTo() {
        WorldTeamLock obj = new WorldTeamLock();
        obj.copyFrom(this);
        return obj;
    }

    @Override
    protected void copyFrom(WorldEntity entity) {
        WorldTeamLock obj = (WorldTeamLock) entity;
        this.id = obj.id;
    }

    @Override
    protected ReentrantLock getLock() {
        return WorldTeamLockManager.getInstance().getLock(this.id);
    }
}
