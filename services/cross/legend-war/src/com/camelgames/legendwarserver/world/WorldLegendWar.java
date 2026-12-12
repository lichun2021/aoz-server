package com.camelgames.legendwarserver.world;

import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

import com.camelgames.doomsdayserver.GameEnums.LegendWarStatus;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.google.common.collect.Lists;

public class WorldLegendWar extends WorldLegendEntity {

    private int startTime;
    private int endTime;
    private LegendWarStatus status = LegendWarStatus.Wait1;
    private int fight1;
    private int fight1End;
    private int fight2;
    private int fight2End;
    private int fight3;
    private int fight3End;
    private int fight4;
    private int fight4End;
    private List<Integer> servers = Lists.newArrayList();
    private int battleServerId;

    @Override
    protected void copyFrom(WorldLegendEntity entity) {
        WorldLegendWar obj = (WorldLegendWar) entity;
        this.id = obj.id;
        this.warId = obj.warId;
        this.startTime = obj.startTime;
        this.endTime = obj.endTime;
        this.status = obj.status;
        this.fight1 = obj.fight1;
        this.fight1End = obj.fight1End;
        this.fight2 = obj.fight2;
        this.fight2End = obj.fight2End;
        this.fight3 = obj.fight3;
        this.fight3End = obj.fight3End;
        this.fight4 = obj.fight4;
        this.fight4End = obj.fight4End;
        this.servers = Lists.newArrayList(obj.servers);
        this.battleServerId = obj.battleServerId;
    }

    public WorldLegendWar(long id) {
        this.id = id;
        this.warId = WorldLegendEntity.NoWar;
    }

    @Override
    protected WorldLegendEntity copyTo() {
        WorldLegendWar obj = new WorldLegendWar(this.id);
        obj.copyFrom(this);
        return obj;
    }

    @Override
    protected ReentrantLock getLock() {
        return null;
    }

    public int getStartTime() {
        return startTime;
    }

    public int getEndTime() {
        return endTime;
    }

    public LegendWarStatus getStatus() {
        return status;
    }

    public int getFight1() {
        return fight1;
    }

    public int getFight1End() {
        return fight1End;
    }

    public int getFight2() {
        return fight2;
    }

    public int getFight2End() {
        return fight2End;
    }

    public int getFight3() {
        return fight3;
    }

    public int getFight3End() {
        return fight3End;
    }

    public int getFight4() {
        return fight4;
    }

    public int getFight4End() {
        return fight4End;
    }

    public List<Integer> getServers() {
        return servers;
    }

    public int getBattleServerId() {
        return battleServerId;
    }

    public void setStartTime(int startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(int endTime) {
        this.endTime = endTime;
    }

    public void setStatus(LegendWarStatus status) {
        this.status = status;
    }

    public void setFight1(int fight1) {
        this.fight1 = fight1;
    }

    public void setFight1End(int fight1End) {
        this.fight1End = fight1End;
    }

    public void setFight2(int fight2) {
        this.fight2 = fight2;
    }

    public void setFight2End(int fight2End) {
        this.fight2End = fight2End;
    }

    public void setFight3(int fight3) {
        this.fight3 = fight3;
    }

    public void setFight3End(int fight3End) {
        this.fight3End = fight3End;
    }

    public void setFight4(int fight4) {
        this.fight4 = fight4;
    }

    public void setFight4End(int fight4End) {
        this.fight4End = fight4End;
    }

    public void setServers(List<Integer> servers) {
        this.servers = servers;
    }

    public void setBattleServerId(int battleServerId) {
        this.battleServerId = battleServerId;
    }

    public boolean inFight() {
        return this.status.inFight();
    }

    public boolean inBattleServer() {
        return this.battleServerId == ConstantConfig.server_id;
    }
}
