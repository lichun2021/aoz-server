package com.camelgames.doomsdayserver.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

import com.camelgames.doomsdayserver.GameEnums.BattleType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleRetreatUser;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCWatchBattle;
import com.camelgames.tools.Time;

public class Battle extends WorldEntity {
    BattleData battleData;
    List<Long> watcherIds = Collections.synchronizedList(new ArrayList<Long>());
    BattleData finalBattleData;

    int totalTime = 0;
    int finishCounter = 0;
    int initRandomSeed;
    long startTime;
    boolean quickFight = false;
    BattleType type = BattleType.normal;
    boolean titanPve = false;
    boolean fighterPve = false;
    long nodeId;
    long firstDefenderId = UserInfo.NO_USER;
    long firstAttackerId = UserInfo.NO_USER;

    //客户端显示用的坐标，第一个进攻者路径的最后一个转折点坐标
    int firstAttackerPosX = 0;
    int firstAttackerPosY = 0;

    long firstDefenderSourceId = UserInfo.NO_USER;
    long firstAttackerSourceId = UserInfo.NO_USER;

    long firstAttackerTroopId = 0;
    boolean finalBattleDataUpdated = false;
    boolean battleDataUpdated = false;
    boolean retreatUsersUpdated = false;
    public List<BattleRetreatUser> retreatUsers;
    RPCWatchBattle.Response watchBattleCache = null;
    int pveGid;
    Object synchronizedObj = new Object();

    public Battle() {

    }

    @Override
    protected WorldEntity copyTo() {
        Battle newBattle = new Battle();
        newBattle.copyFrom(this);
        return newBattle;
    }

    public boolean isPVP() {
        return this.firstAttackerId > 0 && this.firstDefenderId > 0;
    }

    @Override
    protected void copyFrom(WorldEntity entity) {
        Battle source = (Battle) entity;
        this.id = source.id;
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
        this.firstDefenderSourceId = source.firstDefenderSourceId;
        this.firstAttackerSourceId = source.firstAttackerSourceId;
        this.firstAttackerTroopId = source.firstAttackerTroopId;
        this.firstAttackerPosX = source.firstAttackerPosX;
        this.firstAttackerPosY = source.firstAttackerPosY;
        this.type = source.type;
        this.quickFight = source.quickFight;
        this.pveGid = source.pveGid;
        this.titanPve = source.titanPve;
        this.fighterPve = source.fighterPve;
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

        if (firstDefenderId < 0) {
            this.firstDefenderSourceId = firstDefenderId;
        } else {
            WorldUser user = WorldUserManager.getInstance().getUserRead(firstDefenderId);
            if (user != null) {
                this.firstDefenderSourceId = user.getBattleArmySourceId();
            }
        }

    }

    public long getFirstAttackerId() {
        return firstAttackerId;
    }

    public void setFirstAttackerId(long firstAttackerId) {
        this.firstAttackerId = firstAttackerId;
        if (firstAttackerId < 0) {
            this.firstAttackerSourceId = firstAttackerId;
        } else {
            WorldUser user = WorldUserManager.getInstance().getUserRead(firstAttackerId);
            if (user != null) {
                this.firstAttackerSourceId = user.getBattleArmySourceId();
            }
        }
    }
    
    public void setValleyFirstAttackerId(long firstAttackerId) {
        this.firstAttackerId = firstAttackerId;
    }
    
    public void setValleyFirstDefenderId(long firstDefenderId) {
        this.firstDefenderId = firstDefenderId;
    }

    public long getFirstDefenderSourceId() {
        return firstDefenderSourceId;
    }

    public long getFirstAttackerSourceId() {
        return firstAttackerSourceId;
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

    public boolean isAllianceBoss() {
        return type == BattleType.allianceBoss;
    }

    public boolean isActivityMonster() {
        return type == BattleType.activityMonster;
    }

    public boolean isAllianceNpcAttack() {
        MapNode node = MapNodeManager.getInstance().getMapNodeRead(getNodeId());
        boolean ret = false;
        if (node.getType() == GlobalType.mapAllianceFlag) {
            ret = ((AllianceMapNode) node).isAllianceFlagAndBossOpen();
        }
        return ret;
    }

    public RPCWatchBattle.Response getWatchBattleCache() {
        return watchBattleCache;
    }

    public void setWatchBattleCache(RPCWatchBattle.Response watchBattleCache) {
        this.watchBattleCache = watchBattleCache;
    }

    public void update() {
        super.update();
        WorldBattleManager.getInstance().setWatchBattleCache(id, null);
    }

    public boolean isWaterMonster() {
        return this.type == BattleType.WaterMonster;
    }

    public boolean isSummonMonster() {
        return this.type == BattleType.SummonMonster;
    }

    public boolean isPveChapter() {
        return this.type == BattleType.PveChapter;
    }

    public int getPveGid() {
        return pveGid;
    }

    public void setPveGid(int pveGid) {
        this.pveGid = pveGid;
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

    public Object getSynchronizedObj() {
        return synchronizedObj;
    }

    public void setTitanPve(boolean titanPve) {
        this.titanPve = titanPve;
    }

    public void setFighterPve(boolean fighterPve) {
        this.fighterPve = fighterPve;
    }

    public boolean needTitanPveRatio() {
        return this.titanPve || this.type == BattleType.allianceBoss;
    }

    public boolean needFighterPveRatio() {
        return this.fighterPve || this.type == BattleType.allianceBoss;
    }
}
