package com.camelgames.doomsdayserver.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameEnums.AllianceRaidStatus;
import com.google.code.yanf4j.util.ConcurrentHashSet;
import com.google.common.collect.Lists;

public class WorldAllianceRaid extends WorldEntity {
    ReentrantLock nodeLock = null;
    private long startTime;
    private long endTime;
    private AllianceRaidStatus state;
    private long allianceId;
    private long warId;
    private List<Long> allNodeIds = new ArrayList<Long>();
    // 属性不要求绝对正确,所以不需要锁点
    private ConcurrentHashSet<Long> allUsers = new ConcurrentHashSet<Long>();
    private int currentMapIndex;
    private int raidConfId;
    private int mapOffset;

    public WorldAllianceRaid(long warId,int mapOffset) {
        this.id = warId;
        this.warId=warId;
        this.mapOffset = mapOffset;
    }

    @Override
    protected WorldAllianceRaid copyTo() {
        WorldAllianceRaid war = new WorldAllianceRaid(warId,mapOffset);
        war.copyFrom(this);
        return war;
    }

    @Override
    protected void copyFrom(WorldEntity entity) {
        WorldAllianceRaid w = (WorldAllianceRaid) entity;
        this.id = w.id;
        this.mapOffset = w.mapOffset;
        this.allianceId = w.allianceId;
        this.warId = w.warId;
        this.endTime = w.endTime;
        this.id = w.id;
        this.startTime = w.startTime;
        this.state = w.state;
        this.allNodeIds = new ArrayList<Long>(w.allNodeIds);
        this.allUsers = new ConcurrentHashSet<Long>(w.allUsers);
        this.currentMapIndex = w.currentMapIndex;
        this.raidConfId = w.raidConfId;
    }

    @Override
    protected ReentrantLock getLock() {
        synchronized (this) {
            if (nodeLock == null) {
                nodeLock = new ReentrantLock();
            }
            return nodeLock;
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

    public AllianceRaidStatus getState() {
        return state;
    }

    public void setState(AllianceRaidStatus state) {
        this.state = state;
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
        return currentMapIndex;
    }

    public void setMapIndex(int mapIndex2) {
        this.currentMapIndex = mapIndex2;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    @Override
    public void create() {
        super.create();
        if (!Bootstrap.isStarted()) {
            commit();
        }
    }

    public int getConfId() {
        return raidConfId;
    }

    public void setConfId(int confId) {
        this.raidConfId = confId;

    }

    public int getMapOffset() {
        return mapOffset;
    }

    public boolean isFinish() {
        return state == AllianceRaidStatus.finish;
    }

}
