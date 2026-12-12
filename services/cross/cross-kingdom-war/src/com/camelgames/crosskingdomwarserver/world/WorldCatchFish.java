package com.camelgames.crosskingdomwarserver.world;

import java.util.concurrent.locks.ReentrantLock;

public class WorldCatchFish extends WorldEntity {

    ReentrantLock lock = new ReentrantLock();
    
    public WorldCatchFish() {
    }
    
    @Override
    protected WorldEntity copyTo() {
        WorldCatchFish obj = new WorldCatchFish();
        obj.copyFrom(this);
        return obj;
    }

    @Override
    protected void copyFrom(WorldEntity entity) {
        WorldCatchFish obj = (WorldCatchFish) entity;
        this.id = obj.id;
    }

    @Override
    protected ReentrantLock getLock() {
        return WorldCatchFishManager.instance.getLock(id);
    }

}
