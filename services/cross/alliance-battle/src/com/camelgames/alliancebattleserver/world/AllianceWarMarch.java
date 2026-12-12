package com.camelgames.alliancebattleserver.world;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

import com.camelgames.doomsdayserver.GameEnums.MarchType;

public class AllianceWarMarch extends WorldEntity {
    private long userId;
    private long from;
    private long to;
    private long endMarchTime;
    private long marchTime;
    private MarchType marchType;
    private List<Integer> formationData = new ArrayList<Integer>();
    private long lastStayNodeId;
    private long warId;
    
    //只用于标记,不会覆盖source
    private boolean isSpeedUp;

    public AllianceWarMarch(long userId,long warId) {
        this.id = userId;
        this.userId = userId;
        this.warId=warId;
    }

    private AllianceWarMarch() {

    }

    @Override
    protected WorldEntity copyTo() {
        AllianceWarMarch marching = new AllianceWarMarch();
        marching.copyFrom(this);
        return marching;
    }

    @Override
    protected void copyFrom(WorldEntity entity) {
        AllianceWarMarch marching = (AllianceWarMarch) entity;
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

    public void setSpeedUp() {
        this.isSpeedUp = true;
    }

    public boolean isSpeedUp() {
        return this.isSpeedUp;
    }
    

}
