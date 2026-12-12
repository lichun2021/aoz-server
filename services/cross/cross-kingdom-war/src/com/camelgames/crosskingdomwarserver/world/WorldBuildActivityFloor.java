package com.camelgames.crosskingdomwarserver.world;

import java.util.concurrent.locks.ReentrantLock;

public class WorldBuildActivityFloor extends WorldEntity {
    ReentrantLock lock = new ReentrantLock();

    private int floor;

    public WorldBuildActivityFloor(long id) {
        this.id = id;
    }

    @Override
    protected WorldEntity copyTo() {
        WorldBuildActivityFloor obj = new WorldBuildActivityFloor(this.id);
        obj.copyFrom(this);
        return obj;
    }

    @Override
    protected void copyFrom(WorldEntity entity) {
        WorldBuildActivityFloor obj = (WorldBuildActivityFloor) entity;
        this.id = obj.id;
        this.floor = obj.floor;
    }

    @Override
    protected ReentrantLock getLock() {
        synchronized (this) {
            return lock;
        }
    }

    public static long toId(long actId, int groupId) {
        return actId * 1000 + groupId;
    }

    public long getActId() {
        return id / 1000;
    }

    public int getGroupId() {
        return (int) id % 1000;
    }

    public int getFloor() {
        return floor;
    }

    public void setFloor(int floor) {
        this.floor = floor;
    }

}
