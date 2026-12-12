package com.camelgames.valleywarserver.world;

import java.util.concurrent.locks.ReentrantLock;

public class WorldValleyWar extends WorldEntity {

    private long startTime;
    private long endTime;
    private long actId;
    private int battleServerId;
    private long attAllianceId;
    private long defAllianceId;
    private int groupId;
    private int atkScore;
    private int defScore;
    ReentrantLock warLock = new ReentrantLock();
    public WorldValleyWar(long id) {
        this.id = id;
    }

    @Override
    protected WorldEntity copyTo() {
        WorldValleyWar obj = new WorldValleyWar(this.id);
        obj.copyFrom(this);
        return obj;
    }

    @Override
    protected void copyFrom(WorldEntity entity) {
        WorldValleyWar obj = (WorldValleyWar) entity;
        this.id = obj.id;
        this.startTime = obj.startTime;
        this.endTime = obj.endTime;
        this.actId = obj.actId;
        this.battleServerId = obj.battleServerId;
        this.attAllianceId = obj.attAllianceId;
        this.defAllianceId = obj.defAllianceId;
        this.groupId = obj.groupId;
        this.atkScore = obj.atkScore;
        this.defScore = obj.defScore;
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

    public long getEndTime() {
        return endTime;
    }

    public long getActId() {
        return actId;
    }

    public int getBattleServerId() {
        return battleServerId;
    }

    public long getAttAllianceId() {
        return attAllianceId;
    }

    public long getDefAllianceId() {
        return defAllianceId;
    }

    public int getGroupId() {
        return groupId;
    }

    public int getAtkScore() {
        return atkScore;
    }

    public int getDefScore() {
        return defScore;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    public void setActId(long actId) {
        this.actId = actId;
    }

    public void setBattleServerId(int battleServerId) {
        this.battleServerId = battleServerId;
    }

    public void setAttAllianceId(long attAllianceId) {
        this.attAllianceId = attAllianceId;
    }

    public void setDefAllianceId(long defAllianceId) {
        this.defAllianceId = defAllianceId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }

    public void setAtkScore(int atkScore) {
        this.atkScore = atkScore;
    }

    public void setDefScore(int defScore) {
        this.defScore = defScore;
    }

}
