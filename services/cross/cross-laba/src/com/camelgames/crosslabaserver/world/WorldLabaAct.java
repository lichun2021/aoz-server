package com.camelgames.crosslabaserver.world;

import java.util.concurrent.locks.ReentrantLock;

public class WorldLabaAct extends WorldLabaEntity {

    public WorldLabaAct(long activityId) {
        this.id = activityId;
        this.warId = WorldLabaEntity.NoWar;
    }

    @Override
    protected WorldLabaEntity copyTo() {
        WorldLabaAct obj = new WorldLabaAct(this.id);
        obj.copyFrom(this);
        return obj;
    }

    @Override
    protected void copyFrom(WorldLabaEntity entity) {
        WorldLabaAct obj = (WorldLabaAct) entity;
        this.id = obj.id;
        this.warId = obj.warId;
    }

    @Override
    protected ReentrantLock getLock() {
        return WorldLabaActManager.getIntance().getActLock(this.id);
    }

    @Override
    protected void rollback() {
        super.rollback();
    }

}
