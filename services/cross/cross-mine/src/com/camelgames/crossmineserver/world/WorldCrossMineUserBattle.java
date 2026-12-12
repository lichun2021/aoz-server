package com.camelgames.crossmineserver.world;

import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.locks.ReentrantLock;

import com.camelgames.crossmineserver.Bootstrap;

public class WorldCrossMineUserBattle extends WorldCrossMineEntity {
    private long nodeId;
    private Map<Long, Integer> defenceRecord = new TreeMap<>();
    private Map<Integer, Long> historyRecord = new TreeMap<>();
    private long refreshTime;

    public WorldCrossMineUserBattle(long id) {
        this.id = id;
    }

    @Override
    protected WorldCrossMineUserBattle copyTo() {
        WorldCrossMineUserBattle obj = new WorldCrossMineUserBattle(this.id);
        obj.copyFrom(this);
        return obj;
    }

    @Override
    protected void copyFrom(WorldCrossMineEntity entity) {
        WorldCrossMineUserBattle obj = (WorldCrossMineUserBattle) entity;
        this.id = obj.id;
        this.nodeId = obj.nodeId;
        this.refreshTime = obj.refreshTime;
        this.defenceRecord = new TreeMap<>(obj.defenceRecord);
        this.historyRecord = new TreeMap<>(obj.historyRecord);
    }

    @Override
    protected ReentrantLock getLock() {
        return null;
    }

    @Override
    protected void rollback() {
        super.rollback();
    }


    public void create() {
        super.create();
        if (!Bootstrap.isStarted()) {
            commit();
        }
    }

    public int getTotalDefenceCount() {
        int total = 0;
        for (int c : defenceRecord.values()) {
            total += c;
        }
        return total;
    }

    public int getUserAttackCount(long attackUser) {
        return defenceRecord.getOrDefault(attackUser, 0);
    }

    public long getNodeId() {
        return nodeId;
    }

    public long getRefreshTime() {
        return refreshTime;
    }

    public void setNodeId(long nodeId) {
        this.nodeId = nodeId;
    }

    public void setDefenceRecord(Map<Long, Integer> defenceRecord) {
        this.defenceRecord = defenceRecord;
    }

    public void setRefreshTime(long refreshTime) {
        this.refreshTime = refreshTime;
    }

    public void setHistoryRecord(Map<Integer, Long> historyRecord) {
        this.historyRecord = historyRecord;
    }

    public long getHistoryNode(int regionId) {
        Long r = historyRecord.get(regionId);
        return r != null ? r.longValue() : 0;
    }

}
