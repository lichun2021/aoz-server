package com.camelgames.valleywarserver.world;

import java.util.concurrent.locks.ReentrantLock;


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
        return WorldAllianceLockManager.instance.getLock(this.id);
    }

}
