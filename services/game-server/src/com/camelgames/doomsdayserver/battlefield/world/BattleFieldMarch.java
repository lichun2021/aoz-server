package com.camelgames.doomsdayserver.battlefield.world;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.world.WorldEntity;

public class BattleFieldMarch extends BattleFieldWorldEntity {
    private long userId;
    private long from;
    private long to;
    private long endMarchTime;
    private long marchTime;
    private MarchType marchType;
    private List<Integer> formationData = new ArrayList<Integer>();
    private long lastStayNodeId;
    private long warId;

    public BattleFieldMarch(long troopId, long warId,long userId) {
        this.id = troopId;
        this.userId = userId;
        this.warId = warId;
    }

    public BattleFieldMarch(long troopId) {
        this.id = troopId;
    }

    private BattleFieldMarch() {

    }

    @Override
    protected BattleFieldWorldEntity copyTo() {
        BattleFieldMarch marching = new BattleFieldMarch();
        marching.copyFrom(this);
        return marching;
    }

    @Override
    protected void copyFrom(WorldEntity entity) {
        BattleFieldMarch marching = (BattleFieldMarch) entity;
        this.id = marching.id;
        this.from = marching.from;
        this.to = marching.to;
        this.endMarchTime = marching.endMarchTime;
        this.marchType = marching.marchType;
        this.formationData = new ArrayList<Integer>(marching.formationData);
        this.lastStayNodeId = marching.lastStayNodeId;
        this.warId = marching.warId;
        this.userId = marching.userId;
    }

    @Override
    protected ReentrantLock getLock() {
        return null;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getFrom() {
        return from;
    }

    public void setFrom(long from) {
        this.from = from;
    }

    public long getTo() {
        return to;
    }

    public void setTo(long to) {
        this.to = to;
    }

    public long getEndMarchTime() {
        return endMarchTime;
    }

    public void setEndMarchTime(long endMarchTime) {
        this.endMarchTime = endMarchTime;
    }

    public long getMarchTime() {
        return marchTime;
    }

    public void setMarchTime(long marchTime) {
        this.marchTime = marchTime;
    }

    public MarchType getMarchType() {
        return marchType;
    }

    public void setMarchType(MarchType marchType) {
        this.marchType = marchType;
    }

    public List<Integer> getFormationData() {
        return formationData;
    }

    public void setFormationData(List<Integer> formationData) {
        this.formationData = formationData;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }
    
    @Override
    public void create() {
        super.create();
        if (!isServerStarted()) {
            commit();
        }
    }

}
