package com.camelgames.alliancebattleserver.world;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

import com.camelgames.alliancebattleserver.service.LoggerService;
import com.camelgames.doomsdayserver.GameEnums.CrossWarStatus;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.cross.bean.AlliBattle;
import com.camelgames.tools.Time;

public class WorldWatchingBattle extends WorldEntity {
    private long startTime;
    private long finishTime;
    private long endTime;
    private long warFinishTime;
    private boolean stateUpdate;
    private CrossWarStatus state;
    private long attackAllianceId;
    private long defenceAllianceId;
    private long warId;
    private int mapIndex;
    private List<Integer> watchingServers = new ArrayList<Integer>();
    private long lastBroadcastTime;

    public WorldWatchingBattle() {

    }

    @Override
    public void update() {
        // TODO Auto-generated method stub
        super.update();
    }

    public void copyFromEntity(AlliBattle war) {
        this.id = war.getId();
        this.startTime = war.getStartTime();
        this.finishTime = war.getFinishTime();
        this.endTime = war.getEndTime();
        this.state = war.getStatus();
        this.attackAllianceId = war.getAttackAllianceId();
        this.defenceAllianceId = war.getDefendAllianceId();
        this.warId = war.getId();
        this.mapIndex = war.getMapIndex();
        this.lastBroadcastTime = Time.nowLong() - GlobalConf.instance.getAlliBattleLiveDelay();
    }

    public long getStartTime() {
        return startTime;
    }

    public long getAttackAllianceId() {
        return attackAllianceId;
    }

    public long getDefenceAllianceId() {
        return defenceAllianceId;
    }

    public int getMapIndex() {
        return mapIndex;
    }

    public long getWarId() {
        return warId;
    }

    public CrossWarStatus getState() {
        return state;
    }

    public long getEndTime() {
        return endTime;
    }

    @Override
    protected WorldEntity copyTo() {
        WorldWatchingBattle war = new WorldWatchingBattle();
        war.copyFrom(this);
        return war;
    }

    @Override
    protected void copyFrom(WorldEntity entity) {
        WorldWatchingBattle battle = (WorldWatchingBattle) entity;
        this.id = battle.getId();
        this.startTime = battle.getStartTime();
        this.finishTime = battle.getFinishTime();
        this.endTime = battle.getEndTime();
        this.attackAllianceId = battle.getAttackAllianceId();
        this.defenceAllianceId = battle.getDefenceAllianceId();
        this.mapIndex = battle.getMapIndex();
        this.watchingServers = battle.watchingServers;
        // state修改只会在一个finishWar中出现,这个方法不会出现多线程 因为 通过MapNode锁保证
        // 在广播录像的线程中会修改lastBroadcastTime字段, 这个会和state修改的线程产生冲突
        // 为了避免在更新lastBroadcastTime时对mapNode加锁, 增加一个stateUpdate标识,因为更新lastBroadcastTime的地方不会改变state
        // 那么这些地方就不会去修改source的state,这样只会发生lastBroadcastTime 被覆盖,这个覆盖只会让下次同步多传30秒的数据
        if (this.state == null || battle.stateUpdate) {
            this.state = battle.getState();
            this.warFinishTime = battle.warFinishTime;
        }
        this.lastBroadcastTime = battle.lastBroadcastTime;
    }

    public long getLastBroadcastTime() {
        return lastBroadcastTime;
    }

    public void setLastBroadcastTime(long lastBroadcastTime) {
        this.lastBroadcastTime = lastBroadcastTime;
    }

    public long getWarFinishTime() {
        return warFinishTime;
    }

    public void finishWarFinishTime(long warFinishTime, CrossWarStatus status) {
        this.stateUpdate = true;
        this.warFinishTime = warFinishTime;
        this.state = status;
    }

    public void addWatchServer(int server) {
        if (!watchingServers.contains(server)) {
            LoggerService.debug("add watch server :{}", server);
            this.watchingServers.add(server);
        }
    }

    public List<Integer> getWatcherServers() {
        return new ArrayList<Integer>(watchingServers);
    }

    @Override
    protected ReentrantLock getLock() {
        return null;
    }

    public long getFinishTime() {
        return finishTime;
    }

}
