package com.camelgames.valleywarserver.world;

import java.util.concurrent.locks.ReentrantLock;

public class WorldTKWar extends WorldEntity {

    private long startTime;
    private long endTime;
    private long actId;
    private int battleServerId;
    private long attAllianceId;
    private int groupId;
    private int atkScore;
    ReentrantLock warLock = new ReentrantLock();
    
    public WorldTKWar(long id) {
        this.id = id;
    }
    
    @Override
    protected WorldEntity copyTo() {
        WorldTKWar obj = new WorldTKWar(this.id);
        obj.copyFrom(this);
        return obj;
    }

    @Override
    protected void copyFrom(WorldEntity entity) {
        WorldTKWar obj = (WorldTKWar) entity;
        this.id = obj.id;
        this.startTime = obj.startTime;
        this.endTime = obj.endTime;
        this.actId = obj.actId;
        this.battleServerId = obj.battleServerId;
        this.attAllianceId = obj.attAllianceId;
        this.groupId = obj.groupId;
        this.atkScore = obj.atkScore;
    }

    @Override
    protected ReentrantLock getLock() {
        synchronized (this) {
            return warLock;
        }
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public long getEndTime() {
        return endTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    public long getActId() {
        return actId;
    }

    public void setActId(long actId) {
        this.actId = actId;
    }

    public int getBattleServerId() {
        return battleServerId;
    }

    public void setBattleServerId(int battleServerId) {
        this.battleServerId = battleServerId;
    }

    public long getAttAllianceId() {
        return attAllianceId;
    }

    public void setAttAllianceId(long attAllianceId) {
        this.attAllianceId = attAllianceId;
    }

    public int getGroupId() {
        return groupId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }

    public int getAtkScore() {
        return atkScore;
    }

    public void setAtkScore(int atkScore) {
        this.atkScore = atkScore;
    }

}
