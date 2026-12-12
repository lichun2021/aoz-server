package com.camelgames.alliancebattleserver.world;

import java.util.concurrent.locks.ReentrantLock;

public class AlliBattleUserLock extends WorldEntity {
    private long userId;
    ReentrantLock userLock = new ReentrantLock();
    
    public AlliBattleUserLock(long userId) {
        this.userId = userId;
        this.id = userId;
    }

    @Override
    protected WorldEntity copyTo() {
        return this;
    }

    @Override
    protected void copyFrom(WorldEntity entity) {
    }

    @Override
    protected ReentrantLock getLock() {
        synchronized (this) {
            return userLock;
        }
    }

    public Long getUserId() {
        return userId;
    }

    
    

}
