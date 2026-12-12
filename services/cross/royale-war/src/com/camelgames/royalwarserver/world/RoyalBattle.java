package com.camelgames.royalwarserver.world;

import com.camelgames.doomsdayserver.GameEnums.BattleType;
import com.camelgames.doomsdayserver.GameEnums.RoyalWarStatus;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleRetreatUser;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCWatchBattle;
import com.camelgames.tools.Time;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

/**
 * TODO setWarId
 */
public class RoyalBattle extends WorldRoyalEntity {
    BattleData battleData;
    List<Long> watcherIds = Collections.synchronizedList(new ArrayList<Long>());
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
    boolean retreatUsersUpdated = false;
    public List<BattleRetreatUser> retreatUsers;
    RPCWatchBattle.Response watchBattleCache = null;
    int battleSeed;
    RoyalWarStatus status = RoyalWarStatus.Fight1S1;
    
  //客户端显示用的坐标，第一个进攻者路径的最后一个转折点坐标
    int firstAttackerPosX = 0;
    int firstAttackerPosY = 0;

    public RoyalBattle(long id, long warId, int battleField) {
        this.id = id;
        this.warId = warId;
        this.battleField = battleField;
    }

    @Override
    protected WorldRoyalEntity copyTo() {
        RoyalBattle newBattle = new RoyalBattle(this.id, this.warId, this.battleField);
        newBattle.copyFrom(this);
        return newBattle;
    }

    @Override
    protected void copyFrom(WorldRoyalEntity entity) {
        RoyalBattle source = (RoyalBattle) entity;
        this.id = source.id;
        this.warId = source.warId;
        this.battleField = source.battleField;
        if ((source.finalBattleDataUpdated) || (this.finalBattleData == null && source.finalBattleData != null)) {
            this.finalBattleData = source.finalBattleData.copy();
        }
        if (source.battleDataUpdated || (this.battleData == null && source.battleData != null)) {
            this.battleData = source.battleData.copy();
        }
        this.watcherIds = source.watcherIds;
        if (source.retreatUsersUpdated || (this.retreatUsers == null && source.retreatUsers != null)) {
            this.retreatUsers = new ArrayList<BattleRetreatUser>(source.retreatUsers);
        }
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
        this.status = source.status;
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

    public List<Long> getWatcherIds() {
        return Collections.unmodifiableList(watcherIds);
    }

    public void addWatcher(long watcherId) {
        watcherIds.add(watcherId);
    }

    public void removeWatcher(long watcherId) {
        watcherIds.remove(watcherId);
    }

    public List<Long> getCurrentJoinedTroopIds() {
        List<Long> ids = new ArrayList<Long>();
        for (BattleTroopData troopData : battleData.joinedTroopDataList) {
            ids.add(troopData.troopId);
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
        if (retreatUsers == null) {
            retreatUsers = new ArrayList<BattleRetreatUser>();
        }
        retreatUsers.add(retreatUser);
        retreatUsersUpdated = true;
    }

    public List<BattleRetreatUser> getRetreatUsers() {
        if (retreatUsers != null) {
            return Collections.unmodifiableList(retreatUsers);
        } else {
            return Collections.unmodifiableList(new ArrayList<BattleRetreatUser>());
        }
    }

    public boolean isRetreatUser(long userId) {
        if (retreatUsers != null) {
            for (BattleRetreatUser retreatUser : retreatUsers) {
                if (retreatUser.userId == userId) {
                    return true;
                }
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

    public RPCWatchBattle.Response getWatchBattleCache() {
        return watchBattleCache;
    }

    public void setWatchBattleCache(RPCWatchBattle.Response watchBattleCache) {
        this.watchBattleCache = watchBattleCache;
    }

    public void update() {
        super.update();
        WorldRoyalBattleManager.getInstance(this.warId,this.battleField).setWatchBattleCache(id, null);
    }

    public boolean isWaterMonster() {
        return this.type == BattleType.WaterMonster;
    }

    public boolean isRoyalMonster() {
        return type == BattleType.RoyalMonster;
    }

    public int getBattleSeed() {
        return battleSeed;
    }

    public void setBattleSeed(int battleSeed) {
        this.battleSeed = battleSeed;
    }

    public RoyalWarStatus getStatus() {
        return status;
    }
    
    public void setRoyaleWarStatus(RoyalWarStatus status) {
        this.status = status;
    }
    
    public int getFirstAttackerPosX() {
        return firstAttackerPosX;
    }

    public void setFirstAttackerPosX(int firstAttackerPosX) {
        this.firstAttackerPosX = firstAttackerPosX;
    }

    public int getFirstAttackerPosY() {
        return firstAttackerPosY;
    }

    public void setFirstAttackerPosY(int firstAttackerPosY) {
        this.firstAttackerPosY = firstAttackerPosY;
    }
}
