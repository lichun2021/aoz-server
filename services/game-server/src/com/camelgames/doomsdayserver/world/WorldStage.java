package com.camelgames.doomsdayserver.world;

import java.util.concurrent.locks.ReentrantLock;

public class WorldStage extends WorldEntity {

    private static ReentrantLock singletonlock = new ReentrantLock();

    private long stageId;
    private int stageLevel;
    private int startTime;
    private int beginFinishTime;
    private int forceFinishTime;

    public WorldStage() {
        stageId = 0;
        this.id = 0;
    }

    @Override
    protected WorldEntity copyTo() {
        WorldStage obj = new WorldStage();
        obj.copyFrom(this);
        return obj;
    }

    @Override
    protected void copyFrom(WorldEntity entity) {
        WorldStage obj = (WorldStage) entity;
        this.id = obj.id;
        this.stageId = obj.stageId;
        this.stageLevel = obj.stageLevel;
        this.startTime = obj.startTime;
        this.beginFinishTime = obj.beginFinishTime;
        this.forceFinishTime = obj.forceFinishTime;
    }

    @Override
    protected ReentrantLock getLock() {
        return singletonlock;
    }

    public long getStageId() {
        return stageId;
    }

    public void setStageId(long stageId) {
        this.stageId = stageId;
    }

    public int getStageLevel() {
        return stageLevel;
    }

    public void setStageLevel(int stageLevel) {
        this.stageLevel = stageLevel;
    }

    public int getStartTime() {
        return startTime;
    }

    public void setStartTime(int startTime) {
        this.startTime = startTime;
    }

    public int getBeginFinishTime() {
        return beginFinishTime;
    }

    public void setBeginFinishTime(int beginFinishTime) {
        this.beginFinishTime = beginFinishTime;
    }

    public int getForceFinishTime() {
        return forceFinishTime;
    }

    public void setForceFinishTime(int forceFinishTime) {
        this.forceFinishTime = forceFinishTime;
    }
}
