package com.camelgames.expeditionwarserver.world;

import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarStatus;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarType;
import com.google.common.collect.Lists;

public class WorldExpeditionWar extends WorldExpeditionEntity {

    private long startTime;
    private long endTime;
    private ExpeditionWarType warType = ExpeditionWarType.Preseason;
    private ExpeditionWarStatus warStatus = ExpeditionWarStatus.Wait1;
    private long fight1;
    private long fight1End;
    private long fight2;
    private long fight2End;
    private long fight3;
    private long fight3End;
    private int battleServerId;
    private long activityId;
    private int winServerId;
    private long seasonIdx;
    private long loopIdx;
    private List<Integer> flagServerIds = Lists.newArrayList();

    @Override
    protected void copyFrom(WorldExpeditionEntity entity) {
        WorldExpeditionWar obj = (WorldExpeditionWar) entity;
        this.id = obj.id;
        this.warId = obj.warId;
        this.startTime = obj.startTime;
        this.endTime = obj.endTime;
        this.warType = obj.warType;
        this.warStatus = obj.warStatus;
        this.fight1 = obj.fight1;
        this.fight1End = obj.fight1End;
        this.fight2 = obj.fight2;
        this.fight2End = obj.fight2End;
        this.fight3 = obj.fight3;
        this.fight3End = obj.fight3End;
        this.battleServerId = obj.battleServerId;
        this.activityId = obj.activityId;
        this.winServerId = obj.winServerId;
        this.seasonIdx = obj.seasonIdx;
        this.loopIdx = obj.loopIdx;
        this.flagServerIds = Lists.newArrayList(obj.flagServerIds);
    }

    public WorldExpeditionWar(long id) {
        this.id = id;
        this.warId = WorldExpeditionEntity.NoWar;
    }

    @Override
    protected WorldExpeditionEntity copyTo() {
        WorldExpeditionWar obj = new WorldExpeditionWar(this.id);
        obj.copyFrom(this);
        return obj;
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

    public ExpeditionWarType getWarType() {
        return warType;
    }

    public void setWarType(ExpeditionWarType warType) {
        this.warType = warType;
    }

    public ExpeditionWarStatus getWarStatus() {
        return warStatus;
    }

    public void setWarStatus(ExpeditionWarStatus warStatus) {
        this.warStatus = warStatus;
    }

    public long getFight1() {
        return fight1;
    }

    public void setFight1(long fight1) {
        this.fight1 = fight1;
    }

    public long getFight1End() {
        return fight1End;
    }

    public void setFight1End(long fight1End) {
        this.fight1End = fight1End;
    }

    public long getFight2() {
        return fight2;
    }

    public void setFight2(long fight2) {
        this.fight2 = fight2;
    }

    public long getFight2End() {
        return fight2End;
    }

    public void setFight2End(long fight2End) {
        this.fight2End = fight2End;
    }

    public long getFight3() {
        return fight3;
    }

    public void setFight3(long fight3) {
        this.fight3 = fight3;
    }

    public long getFight3End() {
        return fight3End;
    }

    public void setFight3End(long fight3End) {
        this.fight3End = fight3End;
    }

    public int getBattleServerId() {
        return battleServerId;
    }

    public void setBattleServerId(int battleServerId) {
        this.battleServerId = battleServerId;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getWinServerId() {
        return winServerId;
    }

    public void setWinServerId(int winServerId) {
        this.winServerId = winServerId;
    }

    public long getSeasonIdx() {
        return seasonIdx;
    }

    public void setSeasonIdx(long seasonIdx) {
        this.seasonIdx = seasonIdx;
    }

    public long getLoopIdx() {
        return loopIdx;
    }

    public void setLoopIdx(long loopIdx) {
        this.loopIdx = loopIdx;
    }

    public boolean inFight() {
        return this.warStatus == ExpeditionWarStatus.Fight1 || this.warStatus == ExpeditionWarStatus.Fight2 || this.warStatus == ExpeditionWarStatus.Fight3;
    }

    public boolean inBattleServer() {
        return this.battleServerId == ConstantConfig.server_id;
    }

    public List<Integer> getFlagServerIds() {
        return Lists.newArrayList(flagServerIds);
    }

    public void setFlagServerIds(List<Integer> flagServerIds) {
        this.flagServerIds = flagServerIds;
    }

}
