package com.camelgames.alliancebattleserver.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

import com.camelgames.doomsdayserver.GameEnums.BattleType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleRetreatUser;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCWatchAlliBattle;
import com.camelgames.tools.Time;

public class NodeBattle extends WorldEntity {
    BattleData battleData;
    BattleData finalBattleData;

    int totalTime = 0;
    int finishCounter = 0;
    int initRandomSeed;
    long startTime;
    boolean quickFight = false;
    BattleType type = BattleType.normal;
    long nodeId;
    long firstDefenderId = UserInfo.NO_USER;
    long firstAttackerId = UserInfo.NO_USER;
    long firstAttackerTroopId = 0;
    boolean finalBattleDataUpdated = false;
    boolean battleDataUpdated = false;
    public List<BattleRetreatUser> retreatUsers = new ArrayList<BattleRetreatUser>();
    public RPCWatchAlliBattle.Response watchBattleCache = null;
    int battleSeed;

    @Override
    protected WorldEntity copyTo() {
        NodeBattle newBattle = new NodeBattle();
        newBattle.copyFrom(this);
        return newBattle;
    }

    @Override
    protected void copyFrom(WorldEntity entity) {
        NodeBattle source = (NodeBattle) entity;
        this.id = source.id;
        if ((source.finalBattleDataUpdated) || (this.finalBattleData == null && source.finalBattleData != null)) {
            this.finalBattleData = source.finalBattleData.copy();
        }
        if (source.battleDataUpdated || (this.battleData == null && source.battleData != null)) {
            this.battleData = source.battleData.copy();
        }
        this.retreatUsers = new ArrayList<BattleRetreatUser>(source.retreatUsers);
        this.totalTime = source.totalTime;
        this.startTime = source.startTime;
        this.finishCounter = source.finishCounter;
        this.initRandomSeed = source.initRandomSeed;
        this.nodeId = source.nodeId;
        this.firstAttackerId = source.firstAttackerId;
        this.firstDefenderId = source.firstDefenderId;
        this.firstAttackerTroopId = source.firstAttackerTroopId;
        this.type = source.type;
        this.quickFight = source.quickFight;
        this.battleSeed = source.battleSeed;
    }

    public BattleData getFinalBattleData() {
        return finalBattleData;
    }

    public void setFinalBattleData(BattleData finalBattleData) {
        this.finalBattleDataUpdated = this.finalBattleData != null;
        this.finalBattleData = finalBattleData;

    }

    public BattleData getCurrentBattleData() {
        return battleData;
    }

    public void setCurrentBattleData(BattleData battleData) {
        this.battleDataUpdated = this.battleData != null;
        this.battleData = battleData;

    }

    public int getTotalTime() {
        return totalTime;
    }

    public void setTotalTime(int totalTime) {
        this.totalTime = totalTime;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public long getFinishTime() {
        return startTime + totalTime;
    }

    public long getElapsedTime() {
        return (long) (Time.Second * (battleData.snapData.timeNotCounted + battleData.snapData.frameCount * ConstantConfig.battle_frame_time / 1000.0f));
    }

    public long getCurrentTime() {
        return getStartTime() + getElapsedTime();
    }

    @Override
    protected ReentrantLock getLock() {
        return null;
    }

    public long getNodeId() {
        return nodeId;
    }

    public void setNodeId(long nodeId) {
        this.nodeId = nodeId;
    }

    public List<Long> getCurrentJoinedTroopIds() {
        List<Long> ids = new ArrayList<Long>();
        for (BattleTroopData troopData : battleData.joinedTroopDataList) {
            ids.add(troopData.troopId);
        }
        return Collections.unmodifiableList(ids);
    }

    public List<Long> getCurrentJoinedUserIds() {
        List<Long> ids = new ArrayList<Long>();
        for (BattleTroopData troopData : battleData.joinedTroopDataList) {
            ids.add(troopData.userId);
        }
        return Collections.unmodifiableList(ids);
    }

    public List<BattleTroopData> getCurrentJoinedTroopDataList() {
        return Collections.unmodifiableList(battleData.joinedTroopDataList);
    }

    public int getFinishCounter() {
        return finishCounter;
    }

    public void increaseFinishCounter() {
        this.finishCounter++;
    }

    public int getInitRandomSeed() {
        return initRandomSeed;
    }

    public void setInitRandomSeed(int initRandomSeed) {
        this.initRandomSeed = initRandomSeed;
    }

    public BattleType getType() {
        return type;
    }

    public void setType(BattleType type) {
        this.type = type;
    }

    public boolean isFirstFight() {
        return finishCounter == 0;
    }

    public boolean isQuickFight() {
        return quickFight;
    }

    public void setQuickFight(boolean quickFight) {
        this.quickFight = quickFight;
    }

    public boolean isRallyBattle() {
        return type == BattleType.rally;
    }

    public long getFirstDefenderId() {
        return firstDefenderId;
    }

    public void setFirstDefenderId(long firstDefenderId) {
        this.firstDefenderId = firstDefenderId;
    }

    public long getFirstAttackerId() {
        return firstAttackerId;
    }

    public void setFirstAttackerId(long firstAttackerId) {
        this.firstAttackerId = firstAttackerId;
    }

    public long getFirstAttackerTroopId() {
        return firstAttackerTroopId;
    }

    public void setFirstAttackerTroopId(long firstAttackerTroopId) {
        this.firstAttackerTroopId = firstAttackerTroopId;
    }

    public void addRetreatUser(BattleRetreatUser retreatUser) {
        retreatUsers.add(retreatUser);
    }

    public List<BattleRetreatUser> getRetreatUsers() {
        return Collections.unmodifiableList(retreatUsers);
    }

    public boolean isRetreatUser(long userId) {
        for (BattleRetreatUser retreatUser : retreatUsers) {
            if (retreatUser.userId == userId) {
                return true;
            }
        }
        return false;
    }

    public boolean willJoin(long id) {
        for (BattleTroopData troopData : this.getFinalBattleData().joinedTroopDataList) {
            if (troopData.troopId == id) {
                return true;
            }
        }
        return false;
    }

    public boolean isAllianceBoss() {
        return type == BattleType.allianceBoss;
    }

    public boolean isActivityMonster() {
        return type == BattleType.activityMonster;
    }

    public RPCWatchAlliBattle.Response getWatchBattleCache() {
        return watchBattleCache;
    }

    public void setWatchBattleCache(RPCWatchAlliBattle.Response watchBattleCache) {
        this.watchBattleCache = watchBattleCache;
    }

    @Override
    public void update() {
        super.update();
        WorldNodeBattleManager.instance.setWatchBattleCache(id, null);
    }

    public int getBattleSeed() {
        return battleSeed;
    }

    public void setBattleSeed(int battleSeed) {
        this.battleSeed = battleSeed;
    }

}
