package com.camelgames.crossmineserver.world;

import java.util.concurrent.locks.ReentrantLock;

import com.camelgames.crossmineserver.Bootstrap;
import com.camelgames.crossmineserver.configs.MineOutputConfManager;

public class CrossMineNode extends WorldCrossMineEntity {
    private int groupId;
    private int regionId;
    private int level;
    private int nodeIndex;

    private long userId;
    private long startTime;
    private long protectTime;
    private long finishTime;
    private int robbedResource;
    private long power;
    private int pop;

    public CrossMineNode(long id) {
        this.id = id;
    }

    @Override
    protected CrossMineNode copyTo() {
        CrossMineNode obj = new CrossMineNode(this.id);
        obj.copyFrom(this);
        return obj;
    }

    @Override
    protected void copyFrom(WorldCrossMineEntity entity) {
        CrossMineNode obj = (CrossMineNode) entity;
        this.id = obj.id;
        this.groupId = obj.groupId;
        this.regionId = obj.regionId;
        this.level = obj.level;
        this.nodeIndex = obj.nodeIndex;
        this.userId = obj.userId;
        this.startTime = obj.startTime;
        this.protectTime = obj.protectTime;
        this.finishTime = obj.finishTime;
        this.robbedResource = obj.robbedResource;
        this.power = obj.power;
        this.pop = obj.pop;
    }

    @Override
    protected ReentrantLock getLock() {
        return CrossMineNodeManager.getIntance().getMapLock(this.id);
    }

    @Override
    protected void rollback() {
        super.rollback();
    }

    public int getGroupId() {
        return groupId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }

    public int getRegionId() {
        return regionId;
    }

    public void setRegionId(int regionId) {
        this.regionId = regionId;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getNodeIndex() {
        return nodeIndex;
    }

    public void setNodeIndex(int nodeIndex) {
        this.nodeIndex = nodeIndex;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public long getProtectTime() {
        return protectTime;
    }

    public void setProtectTime(long protectTime) {
        this.protectTime = protectTime;
    }

    public long getFinishTime() {
        return finishTime;
    }

    public void setFinishTime(long finishTime) {
        this.finishTime = finishTime;
    }

    public int getRobbedResource() {
        return robbedResource;
    }

    public void setRobbedResource(int robbedResource) {
        this.robbedResource = robbedResource;
    }

    public int getCurrentResourceCount(long now) {
        return Math.max(0, MineOutputConfManager.instance.computeMiningCount(this.regionId, this.level, this.startTime, now) - this.robbedResource);
    }

    public long getPower() {
        return power;
    }

    public void setPower(long power) {
        this.power = power;
    }

    public int getPop() {
        return pop;
    }

    public void setPop(int pop) {
        this.pop = pop;
    }

    public void create() {
        super.create();
        if (!Bootstrap.isStarted()) {
            commit();
        }
    }

}
