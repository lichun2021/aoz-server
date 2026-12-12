package com.camelgames.alliancebattleserver.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

import com.camelgames.doomsdayserver.GameEnums.CrossWarStatus;
import com.google.code.yanf4j.util.ConcurrentHashSet;
import com.google.common.collect.Lists;

public class WorldAllianceWar extends WorldEntity {
    private long startTime;
    private long endTime;
    private CrossWarStatus state;
    private long attackAllianceId;
    private long defenceAllianceId;
    private long warId;
    private List<Long> allNodeIds = new ArrayList<Long>();
    // 属性不要求绝对正确,所以不需要锁点
    private ConcurrentHashSet<Long> allUsers = new ConcurrentHashSet<Long>();
    private int mapIndex;
    // 当触发了结束操作,会设置为true
    private boolean waitingFinish;

    public WorldAllianceWar() {

    }

    @Override
    public void delete() {
        // TODO Auto-generated method stub
        super.delete();
    }
    @Override
    public void update() {
        // TODO Auto-generated method stub
        super.update();
    }
    
    @Override
    protected WorldEntity copyTo() {
        WorldAllianceWar war = new WorldAllianceWar();
        war.copyFrom(this);
        return war;
    }

    @Override
    protected void copyFrom(WorldEntity entity) {
        WorldAllianceWar w = (WorldAllianceWar) entity;
        this.attackAllianceId = w.attackAllianceId;
        this.warId = w.warId;
        this.defenceAllianceId = w.defenceAllianceId;
        this.endTime = w.endTime;
        this.id = w.id;
        this.startTime = w.startTime;
        this.state = w.state;
        this.allNodeIds = new ArrayList<Long>(w.allNodeIds);
        this.allUsers = new ConcurrentHashSet<Long>(w.allUsers);
        this.mapIndex = w.mapIndex;
        this.waitingFinish = w.waitingFinish;
    }

    @Override
    protected ReentrantLock getLock() {
        return null;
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

    public CrossWarStatus getState() {
        return state;
    }

    public void setState(CrossWarStatus state) {
        this.state = state;
    }

    public long getAttackAllianceId() {
        return attackAllianceId;
    }

    public void setAttackAllianceId(long attackAllianceId) {
        this.attackAllianceId = attackAllianceId;
    }

    public long getDefenceAllianceId() {
        return defenceAllianceId;
    }

    public void setDefenceAllianceId(long defenceAllianceId) {
        this.defenceAllianceId = defenceAllianceId;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public List<Long> getAllNodeIds() {
        return Collections.unmodifiableList(allNodeIds);
    }

    public void setAllNodeIds(List<Long> allNodeIds) {
        this.allNodeIds = allNodeIds;
    }

    public List<Long> getAllWatchers() {
        return Lists.newArrayList(allUsers);
    }

    public void addWatcherUser(long user) {
        allUsers.add(user);
    }

    public void removeWatchUser(long userId) {
        allUsers.remove(userId);

    }

    public int getMapIndex() {
        return mapIndex;
    }

    public void setMapIndex(int mapIndex2) {
        this.mapIndex = mapIndex2;
    }

    public boolean isWaitingFinish() {
        return waitingFinish;
    }

    public void setWaitingFinish(boolean waitingFinish) {
        this.waitingFinish = waitingFinish;
    }


}
