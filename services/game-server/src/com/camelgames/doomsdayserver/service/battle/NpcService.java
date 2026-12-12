package com.camelgames.doomsdayserver.service.battle;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.AchieveCate;
import com.camelgames.doomsdayserver.GameEnums.AllianceBatchOperationType;
import com.camelgames.doomsdayserver.GameEnums.AllianceTaskType;
import com.camelgames.doomsdayserver.GameEnums.AutomaticKillMonsterEnum;
import com.camelgames.doomsdayserver.GameEnums.BattleFieldPosition;
import com.camelgames.doomsdayserver.GameEnums.DeviceXpType;
import com.camelgames.doomsdayserver.GameEnums.DiligenceType;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.NpcConfType;
import com.camelgames.doomsdayserver.GameEnums.OperateBattleType;
import com.camelgames.doomsdayserver.GameEnums.RealmTaskType;
import com.camelgames.doomsdayserver.GameEnums.StageTaskType;
import com.camelgames.doomsdayserver.GameEnums.UserPromoteActiveTaskType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.NPC1Reward;
import com.camelgames.doomsdayserver.ServerEnums.AlliMissionType;
import com.camelgames.doomsdayserver.ServerEnums.BattlePassTaskType;
import com.camelgames.doomsdayserver.ServerEnums.DailyTaskType;
import com.camelgames.doomsdayserver.ServerEnums.NewBattlePassTaskType;
import com.camelgames.doomsdayserver.ServerEnums.WorldMissionType;
import com.camelgames.doomsdayserver.bean.ActivityNpcNodeInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.AutomaticKillMonster;
import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.doomsdayserver.bean.BuffBuildingNodeInfo;
import com.camelgames.doomsdayserver.bean.NpcNodeInfo;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserDailyTaskLog;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserPveInfo;
import com.camelgames.doomsdayserver.bean.UserRemKill;
import com.camelgames.doomsdayserver.bean.WaterMonsterNodeInfo;
import com.camelgames.doomsdayserver.bean.activity.common.ArtifactBossActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.Npc6ActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserNpc6Activity;
import com.camelgames.doomsdayserver.bean.activity.user.UserWorldBossActivity;
import com.camelgames.doomsdayserver.bean.mail.Npc4SuccessMail.Npc4TroopData;
import com.camelgames.doomsdayserver.buildActivity.BuildActivityService;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.NpcConf;
import com.camelgames.doomsdayserver.configs.NpcConfManager;
import com.camelgames.doomsdayserver.configs.PveConf.PveLevelConf;
import com.camelgames.doomsdayserver.configs.PveConfManager;
import com.camelgames.doomsdayserver.configs.RemKillBaseConf;
import com.camelgames.doomsdayserver.configs.RemKillLevelConf;
import com.camelgames.doomsdayserver.configs.SummonMonsterRewardConf;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.configs.blackfriday.TaskTypeEnum;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCBattleFight;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.AllianceStageTaskService;
import com.camelgames.doomsdayserver.service.ArtifactBossService;
import com.camelgames.doomsdayserver.service.AutomaticKMService;
import com.camelgames.doomsdayserver.service.BatchOperationService;
import com.camelgames.doomsdayserver.service.BattlePassService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.EmergencyTrainingActivityService;
import com.camelgames.doomsdayserver.service.ExpeditionWarPrepareService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.NewBattlePassService;
import com.camelgames.doomsdayserver.service.Npc6ActivityService;
import com.camelgames.doomsdayserver.service.OpenServerActivityService;
import com.camelgames.doomsdayserver.service.OperateLogService;
import com.camelgames.doomsdayserver.service.RandomTaskService;
import com.camelgames.doomsdayserver.service.RemKillService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.SurpriseBoxService;
import com.camelgames.doomsdayserver.service.TickerNoticeService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.UraniumWishCardActivityService;
import com.camelgames.doomsdayserver.service.UserAchieveService;
import com.camelgames.doomsdayserver.service.UserCityCodeXpService;
import com.camelgames.doomsdayserver.service.UserDailyTaskService;
import com.camelgames.doomsdayserver.service.UserDeviceXpService;
import com.camelgames.doomsdayserver.service.UserDiligenceService;
import com.camelgames.doomsdayserver.service.UserRealmExciteService;
import com.camelgames.doomsdayserver.service.UserRealmTaskService;
import com.camelgames.doomsdayserver.service.UserStageTaskService;
import com.camelgames.doomsdayserver.service.UserStatisticService;
import com.camelgames.doomsdayserver.service.UserTaskService;
import com.camelgames.doomsdayserver.service.VisitNpcService;
import com.camelgames.doomsdayserver.service.WorldStageService;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.AcClActivityService;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceBountyActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.AllianceTreasureActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.ArtifactBossActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.KillMonsterAddActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.KillMonsterExtraActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.NPC4ExtraActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.Npc6ActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.UserPromoteTaskActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.VisitNpcActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.WorldBossActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.WorldBossNewActivityManager;
import com.camelgames.doomsdayserver.service.activity.cycle.CycleGroupRankActManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceMissionService;
import com.camelgames.doomsdayserver.service.alliance.AllianceRallyService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.alliance.AllianceSummonService;
import com.camelgames.doomsdayserver.service.alliance.AllianceTaskService;
import com.camelgames.doomsdayserver.service.blackfriday.BigHitActivityService;
import com.camelgames.doomsdayserver.service.blackfriday.ConnectLineActivityService;
import com.camelgames.doomsdayserver.supercycle.SuperCycleManager;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.ActivityNPCNode;
import com.camelgames.doomsdayserver.world.AllianceBattleManager;
import com.camelgames.doomsdayserver.world.ArtifactBossNode;
import com.camelgames.doomsdayserver.world.Battle;
import com.camelgames.doomsdayserver.world.HalloweenNode;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.Npc6Node;
import com.camelgames.doomsdayserver.world.NpcNode;
import com.camelgames.doomsdayserver.world.SummonMonsterNode;
import com.camelgames.doomsdayserver.world.TerritoryManager;
import com.camelgames.doomsdayserver.world.UraniumMonsterNode;
import com.camelgames.doomsdayserver.world.UserReviewPopManager;
import com.camelgames.doomsdayserver.world.WaterMonsterNode;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldBossNode;
import com.camelgames.doomsdayserver.world.WorldMapRegionManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class NpcService {
    public static final int monster_max_level = 29;
    public static NpcService instance;
    protected GameStorageManager storageManager;
    ConcurrentHashMap<Integer, AtomicInteger> monsterLevelMap = new ConcurrentHashMap<Integer, AtomicInteger>();

    public NpcService() {
        instance = this;
    }

    public NpcNodeInfo create(NpcNodeInfo nodeInfo) {
        storageManager.create(nodeInfo);
        return nodeInfo;
    }
    
    private BuffBuildingNodeInfo create(BuffBuildingNodeInfo buffBuildingNodeInfo) {
    	storageManager.create(buffBuildingNodeInfo);
        return buffBuildingNodeInfo;
  	}

    public void update(NpcNodeInfo nodeInfo) {
        storageManager.update(nodeInfo);
    }

    public void delete(NpcNodeInfo nodeInfo) {
        if (nodeInfo != null)
            storageManager.delete(nodeInfo);
    }

    public UserPveInfo create(UserPveInfo userPveInfo) {
        storageManager.create(userPveInfo);
        return userPveInfo;
    }

    public void processLogin(UserInfo user) {
        UserPveInfo pveInfo = this.getUserPveInfo(user);
        if (pveInfo == null) {
            pveInfo = new UserPveInfo();
            pveInfo.setUserId(user.getId());
            pveInfo.setLastRefreshNpc4CountTime(Time.nowInt());
            pveInfo.setMonsterLevel(-1);
            pveInfo.setRelicCount(0);
            create(pveInfo);
        }
        refreshRelicCount(pveInfo);
    }

    public void update(UserPveInfo pveInfo) {
        storageManager.update(pveInfo);
    }

    public UserPveInfo getUserPveInfo(UserInfo user) {
        return storageManager.getCross(UserPveInfo.class, user.getId());
    }

    public UserPveInfo getUserPveInfo(long userId) {
        return storageManager.getCross(UserPveInfo.class, userId);
    }

    public NpcNodeInfo createNpcNodeInfo(long nodeId, int gid, int level) {
        NpcNodeInfo nodeInfo = new NpcNodeInfo();
        nodeInfo.setNodeId(nodeId);
        nodeInfo.setGid(gid);
        nodeInfo.setCreateTime(Time.nowLong());
        if (gid == GlobalType.mapNpc1.id()) {
            NpcConf conf = NpcConfManager.getInstance().getNpcConfig(gid, level);
            nodeInfo.setLeftCount(conf.getFightCount());
            nodeInfo.setLevel(level);
        } else if (GlobalType.isNpc5(gid)) {
            nodeInfo.setLevel(level);
        }
        create(nodeInfo);
        return nodeInfo;
    }
    
    public BuffBuildingNodeInfo createBuffBuildingNodeInfo(long nodeId, int gid, int level){
    	BuffBuildingNodeInfo buffBuildingNodeInfo = new BuffBuildingNodeInfo();
    	buffBuildingNodeInfo.setNodeId(nodeId);
    	buffBuildingNodeInfo.setGid(gid);
    	buffBuildingNodeInfo.setCreateTime(Time.nowLong());
    	buffBuildingNodeInfo.setLevel(level);
    	
    	create(buffBuildingNodeInfo);
    	
    	return buffBuildingNodeInfo;
    }

  

	public NpcNodeInfo getNpcNodeInfoByNodeId(long nodeId) {
        List<NpcNodeInfo> list = storageManager.query(NpcNodeInfo.class, nodeId);
        if (list.size() == 0) {
            return null;
        } else {
            return list.get(0);
        }
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public BattleTroopData getNpcTroopData(NpcNode node, NpcConf conf) {
        return getNpcTroopData(node, conf.getGid(), conf.getSoldiers());
    }

    public BattleTroopData getNpcTroopData(MapNode node, int gid, Map<Integer, Integer> soliders) {
        TroopFormation formation = new TroopFormation(UserInfo.NPC_USER, soliders);
        BattleTroopData troopData = new BattleTroopData();
        troopData.troopId = 0;
        troopData.userId = UserInfo.NPC_USER;
        troopData.armyId = -1;
        troopData.armySourceId = 0L;
        troopData.arriveTime = 0L;
        troopData.arriveFrame = 0;
        troopData.userView = new ViewUserSimple();
        troopData.userView.id = node.getUserId();
        troopData.userView.name = gid + "";
        troopData.userView.armySourceId = 0L;
        troopData.userView.power = WarriorConfManager.getInstance().getWarriorPower(soliders);
        troopData.userView.x = MapNode.idToX(node.getId());
        troopData.userView.y = MapNode.idToY(node.getId());
        formation.buildData(troopData, BattleFieldPosition.top);
        return troopData;
    }

    public void fightNpc1(NpcNode node, TroopInfo troopInfo) {
        troopInfo.setUsedStamina(0);
        TroopService.instance.update(troopInfo);
        Battle battle = BattleService.instance.startBattle(node);
        battle.setFirstAttackerId(troopInfo.getUserId());
        List<BattleTroopData> troopDataList = new ArrayList<BattleTroopData>();
        NpcConf conf = NpcConfManager.getInstance().getNpcConfig(node.getGid(), node.getLevel());
        BattleTroopData npcTroopData = getNpcTroopData(node, conf);
        troopDataList.add(npcTroopData);
        BattleTroopData userTroopData = BattleService.instance.buildBattleTroopData(battle, node, troopInfo);
        troopDataList.add(userTroopData);
        BattleData battleData = battle.getCurrentBattleData();
        battleData.marchingTroops = troopDataList;

        battleData.attacker = battle.getFirstAttackerId();
        battleData.defender = battle.getFirstDefenderId();
        RPCBattleFight.Response response = BattleService.instance.fight(battleData, 0);
        battle.setFinalBattleData(response.finalBattleData);
        battle.setTotalTime(response.totalTime);
        // LoggerService.debug(response.finalBattleData.toString());
        BattleResult result = BattleResultService.instance.processBattle(battle);
        processNpc1Result(result);
        BattleResultService.instance.sendQuickFightResult(troopInfo.getId(), node, result.isAttackerWin);
        TroopService.instance.withdraw(troopInfo);
        if (result.isAttackerWin) {
            node.delete();
            NpcNodeInfo nodeInfo = this.getNpcNodeInfoByNodeId(node.getId());
            delete(nodeInfo);
            if (troopInfo.getAutomaticKillMonsterIndex() > 0) {
                AutomaticKMService.instance.fillAutomaticKillMonsterLog(troopInfo.getUserId(), AutomaticKillMonsterEnum.KillNpcSuccess.id(), node.getLevel());
            }

        } else {
            if (troopInfo.getAutomaticKillMonsterIndex() > 0) {
                CommonResponse.getUpdate(troopInfo.getUserId()).stopAutomaticKillMonster = true;
                AutomaticKillMonster akm = AutomaticKMService.instance.getAutomaticKillMonster(troopInfo.getUserId());
                if (akm != null) {
                    akm.setAutoState(0);
                    AutomaticKMService.instance.update(akm);
                }
                if (troopInfo.getAutomaticKillMonsterIndex() > 0) {
                    AutomaticKMService.instance.fillAutomaticKillMonsterLog(troopInfo.getUserId(), AutomaticKillMonsterEnum.KillNpcFailed.id(), node.getLevel());
                }
            }
        }
        LoggerService.logBattleStatPve(result.battleReport.getId(), battle.getTotalTime(), battle.getFinalBattleData(), node.getLevel() + 1);
    }

    public boolean canFightNpc4(long userId, NpcConfType type) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        UserPveInfo pveInfo = this.getUserPveInfo(user);
        refreshRelicCount(pveInfo);
        int leftCount = 0;
        if (type == NpcConfType.DefaultType) {
            leftCount = pveInfo.getRelicLeftCount();
            for (TroopInfo troopInfo : TroopService.instance.getTroopInfoList(userId)) {
                if (!TroopService.instance.isWithdraw(troopInfo) && troopInfo.isRallyTroop()) {
                    MapNode node = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getRallyNodeId());
                    if (node.isNpc4()) {
                        leftCount--;
                    }
                }
            }
        } else if (type == NpcConfType.challenge) {
            leftCount = pveInfo.getChallengeLeftCount();
            for (TroopInfo troopInfo : TroopService.instance.getTroopInfoList(userId)) {
                if (!TroopService.instance.isWithdraw(troopInfo) && troopInfo.getMarchType() == MarchType.challengeNpc4)
                    leftCount--;
            }
        }
        return (leftCount > 0);
    }

    private void refreshRelicCount(UserPveInfo pveInfo) {
        if (!Time.isSameDay(pveInfo.getLastRefreshNpc4CountTime() * Time.Second, Time.nowLong())) {
            pveInfo.setLastRefreshNpc4CountTime(Time.nowInt());
            pveInfo.setRelicCount(0);
            update(pveInfo);

            CommonResponse.getUpdate(pveInfo.getUserId()).relicLeftCount = pveInfo.getRelicLeftCount();
        }

        if (!Time.isSameDay(pveInfo.getLastRefreshChallengeCountTime() * Time.Second, Time.nowLong())) {
            pveInfo.setLastRefreshChallengeCountTime(Time.nowInt());
            pveInfo.setChallengeCount(0);
            update(pveInfo);

            CommonResponse.getUpdate(pveInfo.getUserId()).challengeLeftCount = pveInfo.getChallengeLeftCount();
        }
    }

    public void fightNpc4(NpcNode node, TroopInfo leaderTroop) {
        if (leaderTroop.getMarchType() == MarchType.remKill) {
            fightRemKillMulti(node, leaderTroop);
        } else {
            NpcConfType attackType = leaderTroop.getMarchType() == MarchType.challengeNpc4 ? attackType = NpcConfType.challenge : NpcConfType.DefaultType;

            long leaderTroopPower = WarriorConfManager.getInstance().getWarriorPower(leaderTroop.getSoldiers());
            
            List<TroopInfo> troops = new ArrayList<TroopInfo>();
            troops.add(leaderTroop);
            if (leaderTroop.getMarchType() != MarchType.challengeNpc4) {
                troops.addAll(AllianceRallyService.instance.getPartnerTroops(leaderTroop));
            }
            List<NpcConf> levelConfs = NpcConfManager.getInstance().getNpcConfigs(GlobalType.mapNpc4.id(), attackType);
            List<BattleResult> results = new ArrayList<BattleResult>();
            for (int level = 0; level < levelConfs.size(); level++) {
                List<BattleTroopData> troopDataList = new ArrayList<BattleTroopData>();
                BattleTroopData npcTroopData = getNpcTroopData(node, levelConfs.get(level));
                troopDataList.add(npcTroopData);
                Battle battle = BattleService.instance.startBattle(node);

                TroopInfo fightTroop = null; //任何一个还有士兵能够参加战斗的部队
                boolean leaderTroopAvailable = false;
                for (TroopInfo troop : troops) {
                    if (!troop.getSoldiers().isEmpty()) {
                        BattleTroopData userTroopData = BattleService.instance.buildBattleTroopData(battle, node, troop);
                        troopDataList.add(userTroopData);
                        if (fightTroop == null) {
                            fightTroop = troop;
                        }
                        if (troop == leaderTroop) {
                            leaderTroopAvailable = true;
                        }
                    } else {
                        boolean isLeaderTroop = leaderTroop == troop;
                        LoggerService.debug("fightNpc4, find troop without soldiers!troop={}, isLeader={}, node={}, attackType={}", troop.getId(),
                                isLeaderTroop, node.getId(), attackType.toString());
                    }
                }
                if (leaderTroopAvailable) {
                    battle.setFirstAttackerId(leaderTroop.getUserId());
                } else {
                    LoggerService.error("fightNpc4, leader troop without soldiers!leadertroop={}, node={}, attackType", leaderTroop.getId(), node.getId(),
                            attackType.toString());
                    battle.setFirstAttackerId(fightTroop.getUserId()); //理论上fightTroop可能为空，只不过从当前的损兵配置看这样的概率非常低
                }
                BattleData battleData = battle.getCurrentBattleData();
                battleData.marchingTroops = troopDataList;
                battleData.attacker = battle.getFirstAttackerId();
                battleData.defender = battle.getFirstDefenderId();
                RPCBattleFight.Response response = BattleService.instance.fight(battleData, 0);
                battle.setFinalBattleData(response.finalBattleData);
                BattleResult result = BattleResultService.instance.processBattle(battle);
                results.add(result);
                
                if (attackType == NpcConfType.challenge) {
                    LoggerService.debug("challengeNpc4 user:{} level:{} result:{} reportId:{}", leaderTroop.getUserId(), level, result.isAttackerWin, result.battleReport.getId());
                }
                if (!result.isAttackerWin) {
                    break;
                }
            }

            processNpc4Result(node, troops, results, attackType, leaderTroop.getUserId(), leaderTroopPower);
            BattleResultService.instance.sendQuickFightResult(leaderTroop.getId(), node, true);

            for (TroopInfo troop : troops) {
                TroopService.instance.update(troop);
                TroopService.instance.withdraw(troop);

                if (troop.getMarchType() == MarchType.rally || troop.getMarchType() == MarchType.joinRally) {
                    RandomTaskService.instance.recordExploreRuins(troop.getUserId());
                    OperateLogService.instance.logBattle(troop.getUserId(), OperateBattleType.Ruins);
                }
            }
        }
    }

    private void processNpc4Result(NpcNode npcNode, List<TroopInfo> troops, List<BattleResult> results, NpcConfType attackType,  long leaderUserId, long leaderTroopPower) {
        int winLevel = -1;
        for (BattleResult result : results) {
            if (result.isAttackerWin) {
                winLevel++;
            }
        }
        
        if (attackType == NpcConfType.challenge) {
            UserInfo leader = AccountService.instance.getUserInfo(leaderUserId);
            UserPveInfo pve = this.getUserPveInfo(leader);
            if (winLevel > pve.getChallengeLvl()) {
                pve.setChallengeLvl(winLevel);
                pve.setChallengePower(leaderTroopPower);
                this.update(pve);
            }else if (winLevel == pve.getChallengeLvl()) {
                pve.setChallengePower(Math.min(leaderTroopPower, pve.getChallengePower()));
                this.update(pve);
            }
            
            if (pve.getChallengeLvl() > -2 && leaderTroopPower > pve.getChallengePower() && winLevel < pve.getChallengeLvl()) {
                winLevel = pve.getChallengeLvl();
            }
        }
        
        Map<Long, Integer> increasePetXpMap = Maps.newHashMap();
        Set<Long> users = Sets.newHashSet();
        Map<Long, List<Reward>> rewardsMap = Maps.newHashMap();
        // 计算每一关损失
        List<Npc4TroopData> levelDatas = getNpc4LevelTroopData(results);
        for (TroopInfo troopInfo : troops) {
            List<Reward> rewards = giveNpc4Reward(npcNode, troopInfo, winLevel, attackType);
            rewardsMap.put(troopInfo.getUserId(), rewards);
            users.add(troopInfo.getUserId());

            //            if (troopInfo.getPetStamina() > 0) {
            //                int increasePetXp = PetService.instance.addPetXpAfterWar(troopInfo.getUserId(), troopInfo.getPetStamina());
            //                troopInfo.setPetStamina(0);
            //                TroopService.instance.update(troopInfo);
            //                increasePetXpMap.put(troopInfo.getUserId(), increasePetXp);
            //
            //                UserInfo tempUser = AccountService.instance.getUserInfo(troopInfo.getUserId());
            //                UserDailyTaskService.instance.record(tempUser, DailyTaskType.PetAttack, 1);
            //            }
            if (troopInfo.getMarchType() == MarchType.rally || troopInfo.getMarchType() == MarchType.joinRally) {
                UserStageTaskService.instance.recordStageTask(troopInfo.getUserId(), StageTaskType.RallyRunis, winLevel + 1);
//                UserTaskService.instance.recordRallyRunis(troopInfo.getUserId(),1);
                UserDiligenceService.instance.record(troopInfo.getUserId(), DiligenceType.RallyRunis, winLevel + 1);
                UserInfo user = AccountService.instance.getUserInfo(troopInfo.getUserId());
                if(user != null){
                    NewBattlePassService.instance.asynRecord(user, NewBattlePassTaskType.RallyRunis, 1);
                }
            }
            if(troopInfo.getMarchType() == MarchType.rally){
                UserInfo leader = AccountService.instance.getUserInfo(troopInfo.getUserId());
                if(leader != null && leader.hasAlliance()){
                    AllianceStageTaskService.instance.recordStageTask(leader.getAllianceId(), AllianceTaskType.RemAttack, 1);
                }
            }
            UserDeviceXpService.instance.logDeviceXp(troopInfo.getUserId(), DeviceXpType.RallyRuins, troopInfo.getId(), 1);
            UserCityCodeXpService.instance.logCityCodeXp(troopInfo.getUserId(), DeviceXpType.RallyRuins, troopInfo.getId(), 1);
        }

        if (attackType == NpcConfType.DefaultType) {
            addRallyRuinLog(users, winLevel, npcNode.getId());
        }

        // 计算总损失
        Npc4TroopData totalTroopData = getNpc4TotalTroopData(results);
        // 计算个人损失
        Map<Long, Npc4TroopData> userDatas = getNpc4UserTroopData(users, results);
       
        for (long userId : users) {
            OpenServerActivityService.instance.recordDefeatMonstersandRuins2(userId, winLevel);
            Mails.sendNpc4SuccessMail(npcNode, winLevel, rewardsMap, totalTroopData, userDatas, levelDatas, userId, attackType, increasePetXpMap);
            if (attackType == NpcConfType.DefaultType) {
                UserPromoteTaskActivityManager.instance.addUserPromoteTaskActivityScore(AccountService.instance.getUserInfo(userId), UserPromoteActiveTaskType.ruins, 1);
                UserRealmExciteService.instance.recordRallyRuins(userId);
            } else {
                UserRealmExciteService.instance.recordChallengeNpc4(userId);
            }

        }
    }

    private Map<Long, Npc4TroopData> getNpc4UserTroopData(Set<Long> users, List<BattleResult> results) {
        Map<Long, Npc4TroopData> userDatas = Maps.newHashMap();
        for (long userId : users) {
            Npc4TroopData totalTroopData = new Npc4TroopData();
            for (BattleResult result : results) {
                if (result.powerLoseMap.containsKey(userId)) {
                    totalTroopData.setPowerLose(totalTroopData.getPowerLose() + result.powerLoseMap.get(userId));
                }

                if (result.woundedSoliderMap.containsKey(userId)) {
                    totalTroopData.addWoundedSolider(result.woundedSoliderMap.get(userId));
                }
            }

            BattleResult firstResult = results.get(0);
            if (firstResult.survivedSoldierMap.containsKey(userId)) {
                totalTroopData.addTotalSolider(firstResult.survivedSoldierMap.get(userId));
            }
            if (firstResult.woundedSoliderMap.containsKey(userId)) {
                totalTroopData.addTotalSolider(firstResult.woundedSoliderMap.get(userId));
            }
            if (firstResult.deathSoliderMap.containsKey(userId)) {
                totalTroopData.addTotalSolider(firstResult.deathSoliderMap.get(userId));
            }

            BattleResult lastResult = results.get(results.size() - 1);
            if (lastResult.survivedSoldierMap.containsKey(userId)) {
                totalTroopData.addSurvivedSolider(lastResult.survivedSoldierMap.get(userId));
            }
            userDatas.put(userId, totalTroopData);
        }
        return userDatas;
    }

    private Npc4TroopData getNpc4TotalTroopData(List<BattleResult> results) {
        Npc4TroopData totalTroopData = new Npc4TroopData();
        for (BattleResult result : results) {
            totalTroopData.addPowerLose(result.powerLoseMap);

            for (Entry<Long, Map<Integer, Integer>> temp : result.woundedSoliderMap.entrySet()) {
                if (temp.getKey() != UserInfo.NPC_USER)
                    totalTroopData.addWoundedSolider(temp.getValue());
            }
        }

        BattleResult firstResult = results.get(0);
        for (Entry<Long, Map<Integer, Integer>> temp : firstResult.survivedSoldierMap.entrySet()) {
            if (temp.getKey() != UserInfo.NPC_USER)
                totalTroopData.addTotalSolider(temp.getValue());
        }
        for (Entry<Long, Map<Integer, Integer>> temp : firstResult.woundedSoliderMap.entrySet()) {
            if (temp.getKey() != UserInfo.NPC_USER)
                totalTroopData.addTotalSolider(temp.getValue());
        }
        for (Entry<Long, Map<Integer, Integer>> temp : firstResult.deathSoliderMap.entrySet()) {
            if (temp.getKey() != UserInfo.NPC_USER)
                totalTroopData.addTotalSolider(temp.getValue());
        }

        BattleResult lastResult = results.get(results.size() - 1);
        for (Entry<Long, Map<Integer, Integer>> temp : lastResult.survivedSoldierMap.entrySet()) {
            if (temp.getKey() != UserInfo.NPC_USER)
                totalTroopData.addSurvivedSolider(temp.getValue());
        }
        return totalTroopData;
    }

    private List<Npc4TroopData> getNpc4LevelTroopData(List<BattleResult> results) {
        List<Npc4TroopData> levelDatas = Lists.newArrayList();
        for (BattleResult battleResult : results) {
            Npc4TroopData data = new Npc4TroopData();

            data.addPowerLose(battleResult.powerLoseMap);

            for (Entry<Long, Map<Integer, Integer>> temp : battleResult.woundedSoliderMap.entrySet()) {
                if (temp.getKey() != UserInfo.NPC_USER)
                    data.addWoundedSolider(temp.getValue());
            }

            for (Entry<Long, Map<Integer, Integer>> temp : battleResult.survivedSoldierMap.entrySet()) {
                if (temp.getKey() != UserInfo.NPC_USER)
                    data.addTotalSolider(temp.getValue());
            }
            for (Entry<Long, Map<Integer, Integer>> temp : battleResult.woundedSoliderMap.entrySet()) {
                if (temp.getKey() != UserInfo.NPC_USER)
                    data.addTotalSolider(temp.getValue());
            }
            for (Entry<Long, Map<Integer, Integer>> temp : battleResult.deathSoliderMap.entrySet()) {
                if (temp.getKey() != UserInfo.NPC_USER)
                    data.addTotalSolider(temp.getValue());
            }

            for (Entry<Long, Map<Integer, Integer>> temp : battleResult.survivedSoldierMap.entrySet()) {
                if (temp.getKey() != UserInfo.NPC_USER)
                    data.addSurvivedSolider(temp.getValue());
            }

            levelDatas.add(data);
        }

        return levelDatas;
    }

    private List<Reward> giveNpc4Reward(NpcNode npcNode, TroopInfo troopInfo, int winLevel, NpcConfType attackType) {
        UserInfo user = AccountService.instance.getUserInfo(troopInfo.getUserId());
        UserPveInfo pveInfo = getUserPveInfo(user);

        List<Reward> normalRewards = Lists.newArrayList();
        int xp = 0;
        if (NpcConfType.challenge == attackType) { // 王者挑战每层的奖励不应该累计
            if (winLevel != -1) {
                NpcConf conf = NpcConfManager.getInstance().getNpcConfig(GlobalType.mapNpc4.id(), attackType, winLevel);
                xp += conf.getXp();
                normalRewards = RewardUtil.combine(normalRewards, conf.getRandomNormalRewards());
            }
        } else {
            for (int level = 0; level <= winLevel; level++) {
                NpcConf conf = NpcConfManager.getInstance().getNpcConfig(GlobalType.mapNpc4.id(), attackType, level);
                xp += conf.getXp();
                normalRewards = RewardUtil.combine(normalRewards, conf.getRandomNormalRewards());
            }
        }
        if (attackType == NpcConfType.DefaultType) {
            pveInfo.setRelicCount(pveInfo.getRelicCount() + 1);
        } else {
            if (winLevel > -1) {
                pveInfo.setChallengeCount(pveInfo.getChallengeCount() + 1);
            }
        }
        update(pveInfo);
        CommonResponse.getUpdate(user.getId()).relicLeftCount = pveInfo.getRelicLeftCount();
        CommonResponse.getUpdate(user.getId()).challengeLeftCount = pveInfo.getChallengeLeftCount();

        if (xp == 0) {
            normalRewards = RewardUtil.combine(normalRewards);
        } else {
            RewardUtil.combine(normalRewards, new Reward(GlobalType.xp, xp));
        }
        List<Reward> activityReward = NPC4ExtraActivityManager.instance.getReward(winLevel);
        normalRewards = RewardUtil.combine(normalRewards, activityReward);
        RewardService.getInstance().giveRewards(user, normalRewards);
        ActivityManager.addActivityRewardLog(user.getId(), ActivityManager.ruins_extra_reward_name, activityReward, String.valueOf(winLevel), "");
        return normalRewards;
    }

    public NPC1Reward giveNpc1Reward(NpcNode node, TroopInfo troopInfo) {
        List<Reward> normalRewards = Lists.newArrayList();
        List<Reward> extraRewards = Lists.newArrayList();
        List<Reward> firstKillRewards = Lists.newArrayList();
        boolean firstKill = false;

        UserInfo userInfo = AccountService.instance.getUserInfo(troopInfo.getUserId());
        UserPveInfo pveInfo = getUserPveInfo(userInfo);
        NpcConf conf = NpcConfManager.getInstance().getNpcConfig(node.getGid(), node.getLevel());

        List<Reward> activityReward = KillMonsterExtraActivityManager.instance.getReward(node.getLevel());
        float killMonsActRate = KillMonsterAddActivityManager.instance.getAddRate();
        killMonsActRate += CityService.instance.getUserEffectValue(userInfo, TechEffectType.killMonsterXP) / ConstantConfig.base_percent_value;

        AccountService.instance.increaseXp(userInfo, (int) (conf.getXp() * (1 + killMonsActRate)));

        normalRewards.addAll(conf.getRandomNormalRewards());
        if (userInfo.hasAlliance()) {
            if (TerritoryManager.instance.isMapNodeInTerritory(node.getId(), userInfo.getAllianceId())) {
                extraRewards.addAll(conf.getRandomTerritoryRewards());
            }
        }
        if (node.getLevel() == pveInfo.getMonsterLevel() + 1) {
            firstKill = true;
            firstKillRewards.addAll(conf.getFirstKillRewards());
            subMonsterLevel(pveInfo.getMonsterLevel());
            if (firstKill) {
                TickerNoticeService.instance.addKillMonsterNotice(userInfo.getName(), node.getLevel(), node.getGid());
            }
            if (pveInfo.getMonsterLevel() < monster_max_level) {
                pveInfo.setMonsterLevel(pveInfo.getMonsterLevel() + 1);
                CommonResponse.getUpdate(userInfo.getId()).monsterLevel = pveInfo.getMonsterLevel();
                addMonsterLevel(pveInfo.getMonsterLevel());
                WorldUserManager.getInstance().refreshUser(userInfo.getId());
            }
            AccountService.instance.update(userInfo);

            UserReviewPopManager.instance.recordFirstKillMonster(userInfo.getId(), pveInfo.getMonsterLevel(), normalRewards, extraRewards, firstKillRewards, activityReward);
        }

        this.update(pveInfo);

        NPC1Reward npcReward = new NPC1Reward(normalRewards, extraRewards, firstKillRewards, firstKill, activityReward);
        RewardService.getInstance().giveRewards(userInfo, npcReward.getAll());
        ActivityManager.addActivityRewardLog(userInfo.getId(), ActivityManager.common_kill_monster_extra_reward_name, activityReward, String.valueOf(node.getGid()), String.valueOf(node.getLevel()));
        return npcReward;
    }

    public void arriveNpcNode(MapNode mapNode, TroopInfo troopInfo) {
        switch (mapNode.getType()) {
        case mapNpc1:
            fightNpc1((NpcNode) mapNode, troopInfo);
            break;
        case mapNpc4:
            fightNpc4((NpcNode) mapNode, troopInfo);
            break;
        case mapVisitNPC:
            visitHalloweenNode((HalloweenNode) mapNode, troopInfo);
            break;
        case mapNpc6_1:
        case mapNpc6_2:
            fightNpc6((Npc6Node) mapNode, troopInfo);
            break;
        case mapWorldBoss:
        case mapWorldBossNew:
            fightWorldBoss((WorldBossNode) mapNode, troopInfo);
            break;
        case mapNpcArtifact1:
            fightArtifactBoss((ArtifactBossNode) mapNode, troopInfo);
            break;
        case mapNpc7_1:
        case mapNpc7_2:
        case mapNpc7_3:
        case mapNpc7_4:
        case mapNpc7_5:
        case mapNpc7_6:
            fightSummonMonster((SummonMonsterNode) mapNode, troopInfo);
            break;
        case mapUraniumMonster:
            fightUraniumMonsterMulti((UraniumMonsterNode) mapNode, troopInfo);
        	break;
        default:
            TroopService.instance.withdraw(troopInfo);
        }
    }

    public List<BattleTroopData> getActivityMonsterTroopDataByNode(MapNode mapNode) {
        ActivityNPCNode node = (ActivityNPCNode) mapNode;
        return getMonsterTroopDataByNode(node.getUserId(), node.getId(), node.getGid(), node.getLevel(), node.getHp());
    }

    public List<BattleTroopData> getWaterMonsterTroopDataByNode(MapNode mapNode) {
        WaterMonsterNode node = (WaterMonsterNode) mapNode;
        return getMonsterTroopDataByNode(node.getUserId(), node.getId(), node.getGid(), node.getLevel(), node.getHp());
    }

    public List<BattleTroopData> getSummonMonsterTroopDatabyNode(MapNode mapNode) {
        SummonMonsterNode node = (SummonMonsterNode) mapNode;
        return getMonsterTroopDataByNode(node.getUserId(), node.getId(), node.getGid(), node.getLevel(), node.getHp());
    }

    public List<BattleTroopData> getNpc6TroopDataByNode(MapNode mapNode) {
        Npc6Node node = (Npc6Node) mapNode;
        return getMonsterTroopDataByNode(node.getUserId(), node.getId(), node.getGid(), node.getLevel(), 1);
    }

    public List<BattleTroopData> getWorldBossTroopDataByNode(WorldBossNode node) {
        return getMonsterTroopDataByNode(node.getUserId(), node.getId(), node.getGid(), node.getLevel(), 1);
    }

    public List<BattleTroopData> getArtifactBossTroopDataByNode(MapNode mapNode) {
        ArtifactBossNode node = (ArtifactBossNode) mapNode;
        return getMonsterTroopDataByNode(node.getUserId(), node.getId(), node.getGid(), node.getLevel(), 1);
    }
    
    public List<BattleTroopData> getUraniumMonsterTroopDataByNode(UraniumMonsterNode node) {
        return getMonsterTroopDataByNode(node.getUserId(), node.getId(), node.getGid(), node.getLevel(), 1);
    }


    public List<BattleTroopData> getPveChapterTroopDataByNode(MapNode mapNode, int chapterGid) {
        PveLevelConf conf = PveConfManager.getLevelConf(chapterGid);

        Map<Integer, Integer> soliders = Maps.newHashMap(conf.getSoldiersPool());
        TroopFormation formation = new TroopFormation(UserInfo.NPC_USER, soliders);

        BattleTroopData troopData = new BattleTroopData();
        troopData.troopId = TroopInfo.NPC_TROOP_ID;
        troopData.userId = UserInfo.NPC_USER;
        troopData.armyId = -1;
        troopData.armySourceId = 0L;
        troopData.arriveTime = 0L;
        troopData.arriveFrame = 0;
        troopData.userView = new ViewUserSimple();
        troopData.userView.id = mapNode.getUserId();
        troopData.userView.name = mapNode.getGid() + "";
        troopData.userView.armySourceId = 0L;
        troopData.userView.power = WarriorConfManager.getInstance().getWarriorPower(soliders);
        troopData.userView.x = MapNode.idToX(mapNode.getId());
        troopData.userView.y = MapNode.idToY(mapNode.getId());
        formation.buildData(troopData, BattleFieldPosition.top);
        List<BattleTroopData> retList = new ArrayList<BattleTroopData>();
        retList.add(troopData);
        return retList;
    }

    private List<BattleTroopData> getMonsterTroopDataByNode(long userId, long nodeId, int gid, int level, double hp) {
        NpcConf conf = NpcConfManager.getInstance().getNpcConfig(gid, level);

        TroopFormation formation = null;
        if (gid == GlobalType.mapNpc6_2.id()) {
            formation = new TroopFormation(UserInfo.NPC_USER, conf.getSoldiers());
        } else {
            Map<Integer, Double> monsterSoldier = new HashMap<Integer, Double>();
            monsterSoldier.put(conf.getSoldierGid(), hp);
            formation = TroopFormation.createFloatNpcFormation(UserInfo.NPC_USER, monsterSoldier);
        }

        BattleTroopData troopData = new BattleTroopData();
        troopData.troopId = TroopInfo.NPC_TROOP_ID;
        troopData.userId = UserInfo.NPC_USER;
        troopData.armyId = -1;
        troopData.armySourceId = 0L;
        troopData.arriveTime = 0L;
        troopData.arriveFrame = 0;
        troopData.userView = new ViewUserSimple();
        troopData.userView.id = userId;
        troopData.userView.name = gid + "";
        troopData.userView.armySourceId = 0L;
        troopData.userView.power = WarriorConfManager.getInstance().getWarriorPower(conf.getSoldiers());
        troopData.userView.x = MapNode.idToX(nodeId);
        troopData.userView.y = MapNode.idToY(nodeId);
        formation.buildData(troopData, BattleFieldPosition.top);
        List<BattleTroopData> retList = new ArrayList<BattleTroopData>();
        retList.add(troopData);
        return retList;
    }

    public void subMonsterLevel(int level) {
        AtomicInteger atomic = monsterLevelMap.get(level);
        if (atomic == null) {
            atomic = new AtomicInteger();
            monsterLevelMap.put(level, atomic);
        }
        atomic.decrementAndGet();
    }

    public void addMonsterLevel(int level) {
        AtomicInteger atomic = monsterLevelMap.get(level);
        if (atomic == null) {
            atomic = new AtomicInteger();
            AtomicInteger newAtomic = monsterLevelMap.putIfAbsent(level, atomic);
            if (newAtomic != null) {
                atomic = newAtomic;
            }
        }
        atomic.incrementAndGet();
    }

    public int getMonsterLevelCount(int level) {
        int count = 0;
        for (Entry<Integer, AtomicInteger> entry : monsterLevelMap.entrySet()) {
            if (entry.getKey() >= level) {
                count += entry.getValue().get();
            }
        }
        return count;
    }

    public int getMaxOpenMonsterLevel() {
        int level = 9;
        while (getMonsterLevelCount(level) >= 20 && level < monster_max_level) {
            level++;
        }
        return level;
    }

    private void processNpc1Result(BattleResult result) {
        MapNode mapNode = result.mapNode;
        boolean isAttackerWin = result.isAttackerWin;
        List<TroopInfo> troops = result.troops;
        Map<Long, Integer> powerLoseMap = result.powerLoseMap;
        Map<Long, Integer> totalPowerMap = result.powerBeforeBattleMap;
        BattleReport battleReport = result.battleReport;
        Map<Long, Map<Integer, Integer>> survivedSoldierMap = result.survivedSoldierMap;
        Map<Long, Map<Integer, Integer>> woundedSoliderMap = result.woundedSoliderMap;
        Map<Long, Map<Integer, Integer>> deathSoliderMap = result.deathSoliderMap;
        Map<Long, Map<Integer, Integer>> killSoliderMap = result.killSoliderMap;
        Map<Long, NPC1Reward> rewardsMap = Maps.newHashMap();

        Map<Long, Integer> increasePetXpMap = Maps.newHashMap();
        NpcNode node = (NpcNode) mapNode;
        if (isAttackerWin) {
            for (TroopInfo troopInfo : troops) {
                //                if (troopInfo.getPetStamina() > 0) {
                //                    int increasePetXp = PetService.instance.addPetXpAfterWar(troopInfo.getUserId(), troopInfo.getPetStamina());
                //                    troopInfo.setPetStamina(0);
                //                    TroopService.instance.update(troopInfo);
                //
                //                    increasePetXpMap.put(troopInfo.getUserId(), increasePetXp);
                //                    UserInfo tempUser = AccountService.instance.getUserInfo(troopInfo.getUserId());
                //                    UserDailyTaskService.instance.record(tempUser, DailyTaskType.PetAttack, 1);
                //                }

                NPC1Reward temp = giveNpc1Reward(node, troopInfo);
                rewardsMap.put(troopInfo.getUserId(), temp);
                UserInfo user = AccountService.instance.getUserInfo(troopInfo.getUserId());
                UserTaskService.instance.recordAttackNpcVictory(troopInfo.getUserId(), node.getGid());
                UserAchieveService.instance.recordAch(troopInfo.getUserId(), AchieveCate.KillMonster, null, null, null);
                RandomTaskService.instance.recordAttackMonsterSuccess(troopInfo.getUserId());
                LoggerService.debug("fight npc deadSoliders=" + JsonUtils.toString(deathSoliderMap));
                // 统计活动
                CycleGroupRankActManager.instance.recordAttackKillMonster(user, node.getLevel());
                SuperCycleManager.instance.recordNpc(user, node.getLevel());
                OpenServerActivityService.instance.recordDefeatMonstersandRuins1(user.getId(), node.getLevel());
                UserDailyTaskService.instance.record(user, DailyTaskType.AttackMonster, UserDailyTaskLog.DefaultTimes);
                AllianceMissionService.instance.recordMissionValue(user.getId(), user.getAllianceId(), AlliMissionType.KillMonster, 1);
                AllianceStageTaskService.instance.recordStageTask(user.getAllianceId(), AllianceTaskType.KillMonster, 1);
//                UserStageTaskService.instance.recordStageTask(troopInfo.getUserId(), StageTaskType.AttackNpcWin, 1);
                UserStageTaskService.instance.recordStageTask(troopInfo.getUserId(), StageTaskType.KillSpecifyLevelCountMonster, mapNode.getLevel());
//                UserStageTaskService.instance.recordStageTask(troopInfo.getUserId(), StageTaskType.KillSpecifyLevelCountMonster, mapNode.getLevel());
                UserTaskService.instance.recordKillLvlMonster(troopInfo.getUserId(), mapNode.getLevel());
                AllianceTreasureActivityManager.instance.updateAttackMonsterQuestInfo(troopInfo.getUserId());
                AllianceBountyActivityManager.instance.recordBounty(user.getId(), GameEnums.allianceBountyTaskType.slayMonsters.id(), 1);
                EmergencyTrainingActivityService.instance.recordTask(user.getId(), GameEnums.EmergencyTrainingTaskType.slayMonsters, 1);
                ConnectLineActivityService.instance.recordTaskProgress(troopInfo.getUserId(), TaskTypeEnum.KILL_MONSTER.id(), 1);
                BigHitActivityService.instance.recordTaskProgress(troopInfo.getUserId(), TaskTypeEnum.KILL_MONSTER.id(), 1);

                //新手活动合集
                AcClActivityService.instance.recordTaskProgress(troopInfo.getUserId(), TaskTypeEnum.KILL_MONSTER.id(), 1);
                ExpeditionWarPrepareService.instance.recordPrepareTask(troopInfo.getUserId(), TaskTypeEnum.KILL_MONSTER, 1);
                if (user.hasAlliance()) {
                    WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
                    if (worldAlliance != null && AllianceTaskService.instance.openTask(worldAlliance.getId())) {
                        AllianceTaskService.instance.doKillZombieTask(worldAlliance.getId(), 1);
                    }
                }

                WorldStageService.instance.recordZombieKillChange(WorldMissionType.zombieKill3, node.getLevel(), 1);
                WorldStageService.instance.recordZombieKillChange(WorldMissionType.zombieKill6, node.getLevel(), 1);
                WorldStageService.instance.recordZombieKillChange(WorldMissionType.zombieKill10,node.getLevel(), 1);
                UserRealmTaskService.instance.recordLog(troopInfo.getUserId(), RealmTaskType.KillNpc, 1);
                UserRealmExciteService.instance.recordKillMonster(troopInfo.getUserId(), node.getLevel());
                BuildActivityService.instance.recordTask(troopInfo.getUserId(), TaskTypeEnum.KILL_MONSTER, 1);
                UraniumWishCardActivityService.instance.recordTask(troopInfo.getUserId(), TaskTypeEnum.KILL_MONSTER, 1);
                SurpriseBoxService.getInstance().recordTaskProgress(troopInfo.getUserId(), TaskTypeEnum.KILL_MONSTER, 1);
            }
        }
        Mails.sendPveMail(mapNode, isAttackerWin, troops, rewardsMap, powerLoseMap, totalPowerMap, battleReport, survivedSoldierMap, woundedSoliderMap, deathSoliderMap, killSoliderMap, result,
                increasePetXpMap, 0);
    }

    public void deleteActivityNpcNode(ActivityNPCNode node) {
        ActivityNpcNodeInfo npcInfo = getActivityNpcInfoByNodeId(node.getInfoId());
        if (npcInfo != null) {
            storageManager.delete(npcInfo);
        }
        List<TroopInfo> troops = TroopService.instance.getMarchingTroopList(node.getId());
        node.delete();
        // 如果有联盟那么要删除联盟战争
        for (TroopInfo troop : troops) {
            LoggerService.debug("remove AllianceBattleManager troop:{},userId:{}", troop.getId(), troop.getUserId());
            AllianceBattleManager.getInstance().refreshOnRemoveAttackingTroop(troop);
        }
    }

    public void updateActivityNpcHp(ActivityNPCNode node, double hp) {
        ActivityNpcNodeInfo npcInfo = getActivityNpcInfoByNodeId(node.getInfoId());
        if (npcInfo == null) {
            // 创建一个
            npcInfo = createActivityNpcInfo(node.getId(), node.getGid(), node.getLevel(), hp);
        } else {
            npcInfo.setLeftHp(hp);
            storageManager.update(npcInfo);
        }
        node = (ActivityNPCNode) MapNodeManager.getInstance().getMapNodeWrite(node.getId());
        node.needSync();
        node.setLeftHp(hp);
        node.update();
    }

    public void deleteNpcNode(NpcNode node) {
        node.delete();
        NpcNodeInfo nodeInfo = NpcService.instance.getNpcNodeInfoByNodeId(node.getId());
        NpcService.instance.delete(nodeInfo);
    }

    public ActivityNpcNodeInfo createActivityNpcInfo(long nodeId, int gid, int level, double hp) {
        ActivityNpcNodeInfo npcInfo = new ActivityNpcNodeInfo();
        npcInfo.setLeftHp(hp);
        npcInfo.setFightCount(0);
        npcInfo.setGid(gid);
        npcInfo.setLevel(level);
        npcInfo.setNodeId(nodeId);
        npcInfo.setLeftHp(hp);
        storageManager.create(npcInfo);
        return npcInfo;
    }

    private ActivityNpcNodeInfo getActivityNpcInfoByNodeId(long nodeId) {
        ActivityNpcNodeInfo npcInfo = storageManager.get(ActivityNpcNodeInfo.class, nodeId);
        return npcInfo;
    }

    public WaterMonsterNodeInfo createWaterMonster(long nodeId, int gid, int level, double hp, long activityId) {
        WaterMonsterNodeInfo info = new WaterMonsterNodeInfo();
        info.setNodeId(nodeId);
        info.setGid(gid);
        info.setLevel(level);
        info.setHp(hp);
        info.setActivityId(activityId);
        this.storageManager.create(info);
        return info;
    }

    public void updateWaterMonster(WaterMonsterNode node, double hp, long activityId) {
        WaterMonsterNodeInfo info = this.storageManager.get(WaterMonsterNodeInfo.class, node.getInfoId());
        if (info == null) {
            info = createWaterMonster(node.getId(), node.getGid(), node.getLevel(), hp, activityId);
        } else {
            info.setHp(hp);
            this.storageManager.update(info);
        }
        node = (WaterMonsterNode) MapNodeManager.getInstance().getMapNodeWrite(node.getId());
        node.needSync();
        node.setHp(hp);
        node.update();
    }

    public void deleteWaterMonster(WaterMonsterNode node) {
        WaterMonsterNodeInfo info = this.storageManager.get(WaterMonsterNodeInfo.class, node.getInfoId());
        if (info != null) {
            this.storageManager.delete(info);
        }
        List<TroopInfo> troops = TroopService.instance.getMarchingTroopList(node.getId());
        node.delete();
        // 如果有联盟那么要删除联盟战争
        for (TroopInfo troop : troops) {
            LoggerService.debug("remove AllianceBattleManager troop:{},userId:{}", troop.getId(), troop.getUserId());
            AllianceBattleManager.getInstance().refreshOnRemoveAttackingTroop(troop);
        }
    }

    public long getNpcTotalHp(int gid, int level) {
        NpcConf conf = NpcConfManager.getInstance().getNpcConfig(gid, level);
        int soldierGid = conf.getSoldierGid();
        WarriorConf wConf = WarriorConfManager.getInstance().getWarriorConf(soldierGid);
        return wConf.getHp();
    }

    public void visitHalloweenNode(HalloweenNode halloweenNode, TroopInfo troopInfo) {
        UserInfo user = AccountService.instance.getUserInfo(troopInfo.getUserId());
        // 发送奖励邮件
        List<Reward> rewards = VisitNpcActivityManager.instance.visit(halloweenNode.getActivityId(), halloweenNode.getGid(), halloweenNode.getLevel());
        Mails.sendVisitNPCMail(user.getId(), user.getId(), halloweenNode, rewards);
        troopInfo.setUsedStamina(0);
        TroopService.instance.update(troopInfo);
        ActivityService.instance.addVisitNpcSuccess(user.getId(), halloweenNode.getActivityId());

        // 发送失败邮件
        Set<Long> others = Sets.newHashSet(halloweenNode.getMarchingTroops().values());
        others.remove(user.getId());
        for (long uid : others) {
            List<Reward> failedRewards = Lists.newArrayList();
            Mails.sendVisitNPCMail(uid, user.getId(), halloweenNode, failedRewards);
        }

        VisitNpcService.instance.deleteHalloweenNPCInfo(halloweenNode);
        TroopService.instance.withdraw(troopInfo);
    }

    public void fightNpc6(Npc6Node mapNode, TroopInfo troopInfo) {
        Battle battle = BattleService.instance.startBattle(mapNode);
        battle.setFirstAttackerId(troopInfo.getUserId());
        List<BattleTroopData> troopDataList = new ArrayList<BattleTroopData>();
        troopDataList.addAll(getNpc6TroopDataByNode(mapNode));
        troopDataList.add(BattleService.instance.buildBattleTroopData(battle, mapNode, troopInfo));
        BattleData battleData = battle.getCurrentBattleData();
        battleData.marchingTroops = troopDataList;
        battle.setFirstAttackerId(troopInfo.getUserId());
        battleData.attacker = battle.getFirstAttackerId();
        battleData.defender = battle.getFirstDefenderId();

        RPCBattleFight.Response response = BattleService.instance.fight(battleData, 0);
        battle.setFinalBattleData(response.finalBattleData);
        BattleResult battleResult = BattleResultService.instance.processBattle(battle);
        BattleResultService.instance.sendQuickFightResult(battle.getFirstAttackerTroopId(), mapNode, battleResult.isAttackerWin);
        troopInfo.setUsedStamina(0);
        TroopService.instance.update(troopInfo);
        TroopService.instance.withdraw(troopInfo);

        UserInfo firstAttacker = AccountService.instance.getUserInfo(troopInfo.getUserId());

        Npc6ActivityService.instance.refreshUserNpc6Activity(firstAttacker.getId(), mapNode.getActivityId());

        List<Reward> rewards = Lists.newArrayList();
        Npc6ActivityConf currentAct = Npc6ActivityManager.instance.getActivityById(mapNode.getActivityId());

        if (battleResult.isAttackerWin) {
            Npc6ActivityService.instance.deleteNPC6NodeInfo(mapNode);
            if (currentAct != null) {
                rewards.addAll(currentAct.getRewardByLevel(mapNode.getLevel()));

                UserNpc6Activity info = Npc6ActivityService.instance.getUserNpc6Activity(firstAttacker.getId(), currentAct.getId());
                info.attackWin();
                Npc6ActivityService.instance.update(info);
            }
        }
        addKillNpc6RewardLog(troopInfo.getUserId(), rewards);
        Mails.sendAttackNpc6Mail(mapNode, battleResult, rewards, 0);
    }

    public void fightWorldBoss(WorldBossNode mapNode, TroopInfo troopInfo) {
        Assertion.isTrue(mapNode.getGid() == GlobalType.mapWorldBoss.id() || mapNode.getGid() == GlobalType.mapWorldBossNew.id(),
                "world boss node gid error! gid=%d, pos=%s", mapNode.getGid(), mapNode.x() + "," + mapNode.y());
        WorldBossActivityManager currentManager = mapNode.getGid() == GlobalType.mapWorldBoss.id() ? WorldBossActivityManager.instance
                : WorldBossNewActivityManager.instance;
        if (!currentManager.isActive()) {
            LoggerService.error("find un clear world boss node !pos={},{}, user={}, troop={}", mapNode.x(), mapNode.y(), troopInfo.getUserId(),
                    troopInfo.getId());
            mapNode.needSync();
            mapNode.delete();
            TroopService.instance.withdraw(troopInfo);
        } else {
            Battle battle = BattleService.instance.startBattle(mapNode);
            battle.setTitanPve(true);
            battle.setFighterPve(true);
            battle.update();
            battle.setFirstAttackerId(troopInfo.getUserId());
            List<BattleTroopData> troopDataList = new ArrayList<BattleTroopData>();
            troopDataList.addAll(getWorldBossTroopDataByNode(mapNode));
            troopDataList.add(BattleService.instance.buildBattleTroopData(battle, mapNode, troopInfo));
            BattleData battleData = battle.getCurrentBattleData();
            battleData.marchingTroops = troopDataList;
            battle.setFirstAttackerId(troopInfo.getUserId());
            battleData.attacker = battle.getFirstAttackerId();
            battleData.defender = battle.getFirstDefenderId();
            battleData.isWorldBoss = true;
            if (GlobalConf.instance.getAttackRangeRate() != 0d) {
                battleData.attackRangeRate = GlobalConf.instance.getAttackRangeRate();
            }
            RPCBattleFight.Response response = null;
            double worldDamage = 0;
            if (troopInfo.getFighterId() > 0) {
                for (int seed : BattleData.randomSeeds) {
                    BattleData copy = battleData.copy();
                    copy.setRandomSeed(seed);
                    RPCBattleFight.Response tempResonse = BattleService.instance.fight(copy, 0);
                    if (tempResonse.finalBattleData.worldBossDamager > worldDamage) {
                        worldDamage = tempResonse.finalBattleData.worldBossDamager;
                        response = tempResonse;
                        battleData.setRandomSeed(seed);
                    }
                }
            } else {
                response = BattleService.instance.fight(battleData, 0);
            }
            battle.setFinalBattleData(response.finalBattleData);
            battle.getFinalBattleData().isWorldBoss = true;
            BattleResult battleResult = BattleResultService.instance.processBattle(battle);
            BattleResultService.instance.sendQuickFightResult(battle.getFirstAttackerTroopId(), mapNode, battleResult.isAttackerWin);
            troopInfo.setUsedStamina(0);
            TroopService.instance.update(troopInfo);
            TroopService.instance.withdraw(troopInfo);

            if (mapNode.getGid() == GlobalType.mapWorldBoss.id()) {
                List<Reward> rewards = Lists.newArrayList();
                long damage = battle.getFinalBattleData().worldBossDamager.longValue();
                rewards.add(new Reward(GlobalType.xp, GlobalConf.instance.getWorldBossDamageReward(damage)));
                Reward titanDrop1 = GlobalConf.instance.getWorldBossReward1ForTitan();
                Reward titanDrop2 = GlobalConf.instance.getWorldBossReward2ForTitan();
                if (titanDrop1.getCount() > 0) rewards.add(titanDrop1);
                if (titanDrop2.getCount() > 0) rewards.add(titanDrop2);
                UserWorldBossActivity activityData = ActivityService.instance.addUserWorldBossDayCount(troopInfo.getUserId(), damage);
                if (activityData != null) {
                    WorldBossActivityManager.instance.refreshUserRank(activityData.getUserId(), activityData.getDamage());
                    addAttackWorldBossRewardLog(troopInfo.getUserId(), rewards, damage);
                    Mails.sendAttackWorldBossMail(mapNode, battleResult, rewards, damage, activityData.getActivityId(), activityData.getNum());
                }
                UserInfo user = AccountService.instance.getUserInfo(troopInfo.getUserId());
                if(user != null){
                    BattlePassService.instance.asynRecord(user, BattlePassTaskType.MapWorldBossNew, 1);
                }
            } else if (mapNode.getGid() == GlobalType.mapWorldBossNew.id()) {
                List<Reward> rewards = Lists.newArrayList();
                long damage = battle.getFinalBattleData().worldBossDamager.longValue();
                rewards.add(new Reward(GlobalType.highEnergeOre, GlobalConf.instance.getWorldBossNewDamageReward(damage)));
                Reward titanDrop1 = GlobalConf.instance.getNewWorldBossReward1ForTitan();
                Reward titanDrop2 = GlobalConf.instance.getNewWorldBossReward2ForTitan();
                if (titanDrop1.getCount() > 0) rewards.add(titanDrop1);
                if (titanDrop2.getCount() > 0) rewards.add(titanDrop2);
                UserWorldBossActivity activityData = ActivityService.instance.addUserWorldBossNewDayCount(troopInfo.getUserId(), damage);
                if (activityData != null) {
                    WorldBossNewActivityManager.instance.refreshUserRank(activityData.getUserId(), activityData.getDamage());
                    addAttackWorldBossRewardLog(troopInfo.getUserId(), rewards, damage);
                    Mails.sendAttackWorldBossMail(mapNode, battleResult, rewards, damage, activityData.getActivityId(), activityData.getNum());
                }
                
            }
        }
    }

    private void fightRemKillMulti(NpcNode node, TroopInfo leaderTroop) {
        for (int i = 0; i < leaderTroop.getCount(); ++i) {
            fightRemKill(node, leaderTroop);
        }
        TroopService.instance.withdraw(leaderTroop);
    }

    private void fightRemKill(NpcNode node, TroopInfo leaderTroop) {
        UserInfo user = AccountService.instance.getUserInfo(leaderTroop.getUserId());
        UserPveInfo pve = NpcService.instance.getUserPveInfo(user);
        Assertion.isTrue(pve.getRemKillTodayTimes() < GlobalConf.instance.getRemKillTimes(), RPCErrorType.ErrorDataError, "user %d attack rem kill is max today", user.getId());
        RemKillBaseConf conf = ConfigManager.getInstance().getRemKillBaseConfMap().get(leaderTroop.getRemKillGid());
        if (conf.getCount() != -1) {
            Assertion.isTrue(pve.getRemKillTimes(leaderTroop.getRemKillGid()) < conf.getCount(), RPCErrorType.ErrorDataError,
                    "user %d attack rem kill %d is max today", user.getId(), leaderTroop.getRemKillGid());
        }


        UserRemKill rem = RemKillService.instance.getOrCreateRemKills(leaderTroop.getUserId(), leaderTroop.getRemKillGid(), leaderTroop.getRemKillLevel());
        Battle battle = BattleService.instance.startBattle(node);
        battle.setFirstAttackerId(leaderTroop.getUserId());
        List<BattleTroopData> troopDataList = new ArrayList<BattleTroopData>();
        troopDataList.add(getNpcTroopData(node, node.getGid(), rem.getSoliders()));
        troopDataList.add(BattleService.instance.buildBattleTroopData(battle, node, leaderTroop));
        BattleData battleData = battle.getCurrentBattleData();
        battleData.marchingTroops = troopDataList;

        battleData.attacker = battle.getFirstAttackerId();
        battleData.defender = battle.getFirstDefenderId();

        RPCBattleFight.Response response = BattleService.instance.fight(battleData, 0);
        battle.setFinalBattleData(response.finalBattleData);
        BattleResult result = BattleResultService.instance.processBattle(battle);
        
//        Map<Long, Integer> increasePetXpMap = Maps.newHashMap();
        int xp = 0;
//        Map<Integer, Integer> captiveSoldiers = Maps.newHashMap();
        List<Reward> rewards = Lists.newArrayList();
        if (result.isAttackerWin) {
            pve.addRemKill(leaderTroop.getRemKillGid());
            RemKillLevelConf levelConf = conf.getLevelConfs().get(leaderTroop.getRemKillLevel());
            xp = levelConf.getExp();
            rewards.addAll(levelConf.getWinReward());
            rem.setSoliders(levelConf.randomSoliders());
            RemKillService.instance.update(rem);
            pve.addRemPass(leaderTroop.getRemKillGid(), leaderTroop.getRemKillLevel());
            
//
//            if (leaderTroop.getPetStamina() > 0) {
//                int increasePetXp = PetService.instance.addPetXpAfterWar(leaderTroop.getUserId(), leaderTroop.getPetStamina());
//                leaderTroop.setPetStamina(0);
//                TroopService.instance.update(leaderTroop);
//
//                increasePetXpMap.put(leaderTroop.getUserId(), increasePetXp);
//
//                UserDailyTaskService.instance.record(user, DailyTaskType.PetAttack, 1);
//            }
            //连线任务记录废墟战斗次数,打赢才算
            ConnectLineActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.RUINS_EXPLORATION.id(), 1);

            //新手活动合集
            AcClActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.RUINS_EXPLORATION.id(), 1);
            BuildActivityService.instance.recordTask(user.getId(), TaskTypeEnum.RUINS_EXPLORATION, 1);
            ExpeditionWarPrepareService.instance.recordPrepareTask(user.getId(), TaskTypeEnum.RUINS_EXPLORATION, 1);
        }
        UserPromoteTaskActivityManager.instance.addUserPromoteTaskActivityScore(user, UserPromoteActiveTaskType.remKill, 1);


        NpcService.instance.update(pve);
        UserDeviceXpService.instance.logDeviceXp(leaderTroop.getUserId(), DeviceXpType.RemKill, leaderTroop.getId(), 1);
        UserCityCodeXpService.instance.logCityCodeXp(leaderTroop.getUserId(), DeviceXpType.RemKill, leaderTroop.getId(), 1);
        if (rewards.size() > 0) {
            RewardService.getInstance().giveRewards(user, rewards);
        }
        long playBackId = result.battleReport == null ? BattleReport.NO_REPORT : result.battleReport.getId();

        AccountService.instance.increaseXp(user, xp);
        Npc4TroopData totalTroopData = getNpc4TotalTroopData(Lists.newArrayList(result));
        Map<Long, Npc4TroopData> userDatas = getNpc4UserTroopData(Sets.newHashSet(leaderTroop.getUserId()), Lists.newArrayList(result));
        List<Npc4TroopData> levelDatas = getNpc4LevelTroopData(Lists.newArrayList(result));
        Mails.sendAttackRemKillSuccessMail(node, totalTroopData, userDatas, levelDatas, leaderTroop.getUserId(), leaderTroop.getRemKillGid(),
                leaderTroop.getRemKillLevel(), result.isAttackerWin, rewards, xp, playBackId);

        BattleResultService.instance.sendQuickFightResult(leaderTroop.getId(), node, true);

        leaderTroop.setUsedStamina(0);
        TroopService.instance.update(leaderTroop);
        addRemKillReward(leaderTroop.getUserId(), rewards);

        UserStatisticService.instance.refreshAfterBattle(user);
        UserDailyTaskService.instance.record(user, DailyTaskType.RemAttack, 1);
        OperateLogService.instance.logBattle(user.getId(), OperateBattleType.Rebel);
        OperateLogService.instance.logRemKillLevel(user.getId(), leaderTroop.getRemKillGid(), leaderTroop.getRemKillLevel());
        UserRealmExciteService.instance.recordRemKill(user.getId());
    }

    public void addCaptiveSoldiersLog(long userId, long troopId, Map<Integer, Integer> soldiers) {
        try {
            for (Entry<Integer, Integer> ent : soldiers.entrySet()) {
                RewardLog log = new RewardLog(ent.getKey(), ent.getValue(), 0);
                log.setLogName("captive_soldiers");
                RequestContext.addRewardLog(userId, log);
            }
        } catch (Exception e) {
            LoggerService.error("add captive_soldiers log error");
        }
    }

    public void addRallyRuinLog(Set<Long> users, int winLevel, long nodeId) {
        try {
            for (long userId : users) {
                RewardLog log = new RewardLog(0, 0, 0, String.valueOf(winLevel), String.valueOf(nodeId));
                log.setLogName("rally_ruins");
                RequestContext.addRewardLog(userId, log);
            }
        } catch (Exception e) {
            LoggerService.error("add captive_soldiers log error");
        }
    }

    public void addRemKillReward(long userId, List<Reward> rewards) {
        try {
            for (Reward reward : rewards) {
                RewardLog log = new RewardLog(reward.getId(), reward.getLevel(), reward.getCount());
                log.setLogName("rem_kill_reward");
                RequestContext.addRewardLog(userId, log);
            }
        } catch (Exception e) {
            LoggerService.error("add rem_kill_reward log error");
        }
    }

    public void addKillNpc6RewardLog(long userId, List<Reward> rewards) {
        try {
            for (Reward reward : rewards) {
                RewardLog log = new RewardLog(reward.getId(), reward.getLevel(), reward.getCount());
                log.setLogName("kill_npc6");
                RequestContext.addRewardLog(userId, log);
            }
        } catch (Exception e) {
            LoggerService.error("add kill_npc6 log error");
        }
    }
    
    public void addAttackWorldBossRewardLog(long userId, List<Reward> rewards, long damage) {
        try {
            for (Reward reward : rewards) {
                RewardLog log = new RewardLog(reward.getId(), reward.getLevel(), reward.getCount(), new Long(damage).toString());
                log.setLogName("attack_world_boss");
                RequestContext.addRewardLog(userId, log);
            }
        } catch (Exception e) {
            LoggerService.error("add attack world boss reward log error");
        }
    }

//    public int getBuffBuildingEffectValue(UserInfo user, TechEffectType effectType) {
//        if (user.hasAlliance()) {
//            return getBuffBuildingEffectValue(user.getAllianceId(), effectType);
//        } else {
//            return 0;
//        }
//    }

//    public int getBuffBuildingEffectValue(long allianceId, TechEffectType effectType) {
//        int value = 0;
//        Set<Long> buffBuildings = TerritoryManager.instance.getAllBuffBuildingInAllianceTerritory(allianceId);
//        Map<Integer, List<Long>> sortedBuffBuidingsMap = TerritoryManager.instance.getSortedAllianceBuffBuildMapInAllianceTerritory(allianceId);
//        int eachTypeBuffBuildingLimit = GlobalConf.instance.getBuffBuildingsNumberLimit();
//        
//        for(long nodeId : buffBuildings){
//            MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(nodeId);
//            if(mapNode != null && mapNode.isBuffBuildingNode()){
//                BuffBuildingNode buffBuildingNode = (BuffBuildingNode) mapNode;
//                List<Long> buffBuildingList = sortedBuffBuidingsMap.get(mapNode.getGid());
//                if(buffBuildingList.indexOf(mapNode.getId()) >= eachTypeBuffBuildingLimit){
//                    continue; 
//                }
//                MapBuildingConf mapBuildingConf = MapBuildingConfManager.getInstance().getMapBuildingConf(buffBuildingNode.getTypeId(), buffBuildingNode.getLevel());
//                Map<Integer, Integer> effectMap = GameUtility.convertIntListToMap(mapBuildingConf.getBuffEffectList());
//                if(effectMap.containsKey(effectType.getId())){
//                    value += effectMap.get(effectType.getId());
//                }
//            }
//        }
//        return value;
//    }
    
//    public Map<Integer,Integer> getBuffBuildingEffectMap(UserInfo user){
//        Map<Integer, Integer> buffBuildingEffectMap = Maps.newHashMap();
//        if (user.hasAlliance()) {
//            Set<Long> buffBuildings = TerritoryManager.instance.getAllBuffBuildingInAllianceTerritory(user.getAllianceId());
//            Map<Integer, List<Long>> sortedBuffBuidingsMap = TerritoryManager.instance.getSortedAllianceBuffBuildMapInAllianceTerritory(user.getAllianceId());
//            int eachTypeBuffBuildingLimit = GlobalConf.instance.getBuffBuildingsNumberLimit();
//            
//            for(long nodeId : buffBuildings){
//                MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(nodeId);
//                if(mapNode != null && mapNode.isBuffBuildingNode()){
//                    BuffBuildingNode buffBuildingNode = (BuffBuildingNode) mapNode;
//                    List<Long> buffBuildingList = sortedBuffBuidingsMap.get(mapNode.getGid());
//                    if(buffBuildingList.indexOf(mapNode.getId()) >= eachTypeBuffBuildingLimit){
//                        continue; 
//                    }
//                    MapBuildingConf mapBuildingConf = MapBuildingConfManager.getInstance().getMapBuildingConf(buffBuildingNode.getTypeId(), buffBuildingNode.getLevel());
//                    Map<Integer, Integer> effectMap = GameUtility.convertIntListToMap(mapBuildingConf.getBuffEffectList());
//                    for(Entry<Integer,Integer> entry : effectMap.entrySet()){
//                       int oldValue = buffBuildingEffectMap.get(entry.getKey()) == null ? 0 : buffBuildingEffectMap.get(entry.getKey());
//                       buffBuildingEffectMap.put(entry.getKey(), oldValue + entry.getValue());
//                    }
//                }
//            }
//        } 
//        return buffBuildingEffectMap;
//    }

    public void testResetAllMonsterKill() {
        JdbcDBTool dbTool = storageManager.getMysqlStorageProvider().getDbTool();
        List<UserPveInfo> infos = dbTool.queryList("select * from " + UserPveInfo.EntryTableName + " where monster_level <> -1", UserPveInfo.class,
                new Object[] {});
        for (UserPveInfo i : infos) {
            UserPveInfo info = storageManager.getCross(UserPveInfo.class, i.getUserId());
            info.setMonsterLevel(-1);
            storageManager.update(info);
        }
        this.monsterLevelMap.clear();
    }

    public void testAddMonsterKill(int dataLevel, int count) {
        for (int i = 0; i < count; ++i) {
            this.addMonsterLevel(dataLevel);
        }
    }

    public List<String> testViewGlobalMonsterKill() {
        List<String> list = new ArrayList<String>();
        int maxLevel = getMaxOpenMonsterLevel();
        int minLevel = 0;

        list.add("当前全局怪物的等级区间是[" + (1 + minLevel) + "," + (maxLevel + 1) + "]");
        for (int index = 0; index <= maxLevel; index++) {
            AtomicInteger count = monsterLevelMap.get(index);
            list.add("怪物等级[" + (1 + index) + "] 当前系统统计击杀的不同用户数(不是次数)为" + (count != null ? count.intValue() : 0));
        }
        return list;
    }

    private void fightSummonMonster(SummonMonsterNode node, TroopInfo leaderTroop) {
        Battle battle = BattleService.instance.startBattle(node);
        battle.setFirstAttackerId(leaderTroop.getUserId());
        List<BattleTroopData> troopDataList = new ArrayList<BattleTroopData>();
        troopDataList.addAll(getSummonMonsterTroopDatabyNode(node));

        List<TroopInfo> troops = new ArrayList<TroopInfo>();
        troops.add(leaderTroop);
        troops.addAll(AllianceRallyService.instance.getPartnerTroops(leaderTroop));
        for (TroopInfo troop : troops) {
            troopDataList.add(BattleService.instance.buildBattleTroopData(battle, node, troop));
        }

        BattleData battleData = battle.getCurrentBattleData();
        battleData.marchingTroops = troopDataList;
        battleData.attacker = battle.getFirstAttackerId();
        battleData.defender = battle.getFirstDefenderId();

        RPCBattleFight.Response response = BattleService.instance.fight(battleData, 0);
        battle.setFinalBattleData(response.finalBattleData);
        BattleResult battleResult = BattleResultService.instance.processBattle(battle);
        Set<Long> attackers = battleResult.attackers;
        long firstAttackerId = attackers.iterator().next();
        UserInfo firstAttacker = AccountService.instance.getUserInfo(firstAttackerId);
        SummonMonsterNode npcNode = (SummonMonsterNode) battleResult.mapNode;
        NpcConf conf = NpcConfManager.getInstance().getNpcConfig(npcNode.getGid(), npcNode.getLevel());
        NpcBattleResult npcBattleResult = BattleResultService.instance.processActivityNpcResult(battle, battleResult, conf);
        if (battle.isQuickFight()) {
            BattleResultService.instance.sendQuickFightResult(battle.getFirstAttackerTroopId(), npcNode, battleResult.isAttackerWin);
        }

        WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(npcBattleResult.conf.getSoldierGid());
        long bossLeftHp = npcBattleResult.getBossLeftHp();
        long totalHp = warriorConf.getHp();

        for (TroopInfo troopInfo : battleResult.troops) {
            long userId = troopInfo.getUserId();
            long damageScore = 0;
            long damagePersent = 0;
            if (npcBattleResult.damageScoreMap.containsKey(userId)) {
                damageScore = npcBattleResult.damageScoreMap.get(userId);
                damagePersent = Math.round(npcBattleResult.userDamageMap.get(userId) * 1000);
            }
            List<Reward> scoreRewards = null;
            if (battleResult.isAttackerWin) {
                scoreRewards = SummonMonsterRewardConf.getDamageReward(npcNode.getGid(), npcNode.getLevel(), damagePersent);
                if (scoreRewards.isEmpty()) {
                    scoreRewards = SummonMonsterRewardConf.getMinReward(userId);
                }
            }
            Mails.sendActivityBossScoreMail(userId, damageScore, warriorConf.getHp(), damagePersent, conf.getSoldierGid(), npcNode.getLevel(), battleResult,
                    scoreRewards, bossLeftHp, totalHp);
            if (battleResult.isAttackerWin) {
                ActivityManager.addActivityRewardLog(userId, ActivityManager.summon_monster_score_reward_name, scoreRewards, String.valueOf(npcNode.getGid()),
                        String.valueOf(npcNode.getLevel()), String.valueOf(damageScore));
            }
        }

        if (battleResult.isAttackerWin) {
            if (firstAttacker.hasAlliance()) {
                List<AllianceMember> members = AllianceService.instance.getAllianceMembers(firstAttacker.getAllianceId());
                for (AllianceMember mem : members) {
                    List<Reward> killRewards = SummonMonsterRewardConf.getKillReward(npcNode.getGid(), npcNode.getLevel());
                    if (killRewards.isEmpty()) {
                        killRewards = SummonMonsterRewardConf.getMinReward(mem.getUserId());
                    }
                    Mails.sendActivityBossKillMailByUser(killRewards, mem.getUserId(), true, conf.getSoldierGid());
                    ActivityManager.addActivityRewardLog(mem.getUserId(), ActivityManager.summon_monster_alli_kill_reward_name, killRewards, String.valueOf(npcNode.getGid()), String.valueOf(npcNode
                            .getLevel()), String.valueOf(mem.getAllianceId()));
                }
            } else {
                LoggerService.error("fight summon monster! can not find alliance! firstAttacker {}", firstAttacker.getId());
            }
            AllianceSummonService.instance.deleteSummonNode(npcNode);
        } else {
            BattleService.instance.startWaitingAttack(npcNode);
        }

        for (TroopInfo troopInfo : battleResult.troops) {
            troopInfo.setUsedStamina(0);
            TroopService.instance.update(troopInfo);
        }

        for (TroopInfo troopInfo : battleResult.troops) {
            if (troopInfo.getSoldiers().isEmpty()) {
                TroopService.instance.safeRemove(troopInfo);
            } else {
                TroopService.instance.withdraw(troopInfo);
            }
        }
    }

    private void fightArtifactBoss(ArtifactBossNode node, TroopInfo leaderTroop) {
        Battle battle = BattleService.instance.startBattle(node);
        battle.setFirstAttackerId(leaderTroop.getUserId());
        List<BattleTroopData> troopDataList = new ArrayList<BattleTroopData>();
        troopDataList.addAll(getArtifactBossTroopDataByNode(node));

        List<TroopInfo> troops = new ArrayList<TroopInfo>();
        troops.add(leaderTroop);
        troops.addAll(AllianceRallyService.instance.getPartnerTroops(leaderTroop));
        int troopCount = troops.size();
        for (TroopInfo troop : troops) {
            troopDataList.add(BattleService.instance.buildBattleTroopData(battle, node, troop));
        }

        BattleData battleData = battle.getCurrentBattleData();
        battleData.marchingTroops = troopDataList;
        battleData.attacker = battle.getFirstAttackerId();
        battleData.defender = battle.getFirstDefenderId();

        RPCBattleFight.Response response = BattleService.instance.fight(battleData, 0);
        battle.setFinalBattleData(response.finalBattleData);
        BattleResult battleResult = BattleResultService.instance.processBattle(battle);
        // 同步数据
        //CrossOptimizeManager.sendGetBattleResultMessage(battle.getWatcherIds(), battle.getId(), battleResult.isAttackerWin);

        Set<Long> attackers = battleResult.attackers;
        long firstAttackerId = attackers.iterator().next();
        UserInfo firstAttacker = AccountService.instance.getUserInfo(firstAttackerId);
        ArtifactBossNode npcNode = (ArtifactBossNode) battleResult.mapNode;
        NpcConf conf = NpcConfManager.getInstance().getNpcConfig(npcNode.getGid(), npcNode.getLevel());
        NpcBattleResult npcBattleResult = BattleResultService.instance.processActivityNpcResult(battle, battleResult, conf);
        if (battle.isQuickFight()) {
            BattleResultService.instance.sendQuickFightResult(battle.getFirstAttackerTroopId(), npcNode, battleResult.isAttackerWin);
        }

        ArtifactBossActivityConf actConf = ArtifactBossActivityManager.instance.getCurrentActivity();

        WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(npcBattleResult.conf.getSoldierGid());
        long bossLeftHp = npcBattleResult.getBossLeftHp();
        long totalHp = warriorConf.getHp();
        int warriorLvl = warriorConf.getLevel();
        for (TroopInfo troopInfo : battleResult.troops) {
            troopInfo.setUsedStamina(0);
            troopInfo.setPetStamina(0);
            TroopService.instance.update(troopInfo);

            long userId = troopInfo.getUserId();
            long damageScore = 0;
            long damagePersent = 0;
            if (npcBattleResult.damageScoreMap.containsKey(userId)) {
                damageScore = npcBattleResult.damageScoreMap.get(userId);
                damagePersent = Math.round(npcBattleResult.userDamageMap.get(userId) * 1000);
            }
            ArtifactBossService.instance.logFight(userId, node, battleResult.isAttackerWin);
            List<Reward> scoreRewards = Lists.newArrayList();
            if (battleResult.isAttackerWin) {
                scoreRewards = ArtifactBossActivityManager.instance.getUserKillReward(userId, npcNode.getActivityId(), npcNode.getGid(), npcNode.getLevel(),
                        troopCount, damagePersent);
                Mails.sendActivityBossScoreMail(userId, damageScore, warriorConf.getHp(), damagePersent, conf.getSoldierGid(), warriorLvl, battleResult,
                        scoreRewards, bossLeftHp, totalHp);
                ActivityManager.addActivityRewardLog(userId, ActivityManager.artifact_boss_score_reward_name, scoreRewards, String.valueOf(npcNode.getGid()),
                        String.valueOf(warriorLvl), String.valueOf(damageScore));
                UserRealmExciteService.instance.recordKillArtifactBoss(userId, npcNode.getLevel());
            } else {
                Mails.sendActivityBossScoreMail(userId, damageScore, warriorConf.getHp(), damagePersent, conf.getSoldierGid(), warriorLvl, battleResult,
                        scoreRewards, bossLeftHp, totalHp);
                //
                //                Mails.sendAttackTreasureMail(userId, node, battleResult, scoreRewards);
            }
            ArtifactBossService.instance.logFight(userId, node, scoreRewards);
            //UserArtifactService.instance.logFight(userId, node, battleResult.isAttackerWin);
        }

        // 这行代码有深意
        for (TroopInfo troopInfo : battleResult.troops) {
            if (troopInfo.getSoldiers().isEmpty()) {
                TroopService.instance.safeRemove(troopInfo);
            } else {
                TroopService.instance.withdraw(troopInfo);
            }
        }
        if (battleResult.isAttackerWin) {
            WorldMapRegionManager.instance.addArtifactBossKill(npcNode.getId(), npcNode.getLevel());
            ArtifactBossService.instance.deleteArtifactBossNode(npcNode);
            if (firstAttacker.hasAlliance()) {
                BatchOperationService.instance.createAllianceBatchOperation(firstAttacker.getAllianceId(), AllianceBatchOperationType.AllianceBoss, 1);
            }
        } else {
            ArtifactBossService.instance.updateArtifactBossNode(npcNode, actConf.getId());
            BattleService.instance.startWaitingAttack(npcNode);
        }
    }

    public boolean needLowNpc(UserInfo user, int lvl) {
        /**
         * 防止开新服时新用户集体飞到中心区域,玩家不停的findNode但是不去打怪,把中心区域点占满,每个用户只在首次使用查找功能时创建怪物,优化玩家第一次打怪时的行军体验
         */
        if (!user.isLocalUser() || user.getCreateTime() + Time.DailyTime <= Time.nowInt()) {
            return false;
        }
        if (CityService.instance.getCityLevel(user.getId()) >= 14) {
            return false;
        }
        UserPveInfo pve = this.getUserPveInfo(user.getId());
        if (pve == null || pve.hasLowNpc(lvl)) {
            return false;
        }
        pve.addLowNpc(lvl);
        this.update(pve);
        return true;
    }

    public void fightUraniumMonsterMulti(UraniumMonsterNode mapNode, TroopInfo troopInfo) {
        int fightCount = troopInfo.getUsedUraniumMonsterItem();
        boolean hasWin = false;
        for (int i = 0; i < fightCount; i++) {
            if (!fightUraniumMonster(mapNode, troopInfo)) {
                break;
            } else {
                hasWin = true;
            }
            if (troopInfo.getUsedStamina() == 0 || troopInfo.getUsedUraniumMonsterItem() == 0) {
                break;
            }
        }
        if (hasWin) {
            BattleResultService.instance.sendQuickFightResult(troopInfo.getId(), mapNode, true);
        }
        TroopService.instance.withdraw(troopInfo);
    }
    
    public boolean fightUraniumMonster(UraniumMonsterNode mapNode, TroopInfo troopInfo) {
    	LoggerService.debug("fightUraniumMonster user:{}",troopInfo.getUserId());
        Assertion.isTrue(mapNode.getGid() == GlobalType.mapUraniumMonster.id(),
                "uranium monster node gid error! gid=%d, pos=%s", mapNode.getGid(), mapNode.x() + "," + mapNode.y());
        Battle battle = BattleService.instance.startBattle(mapNode);
        battle.setTitanPve(true);
        battle.setFighterPve(true);
        battle.update();
        battle.setFirstAttackerId(troopInfo.getUserId());
        battle.setFirstAttackerTroopId(troopInfo.getId());
        List<BattleTroopData> troopDataList = new ArrayList<BattleTroopData>();
        troopDataList.addAll(getUraniumMonsterTroopDataByNode(mapNode));
        troopDataList.add(BattleService.instance.buildBattleTroopData(battle, mapNode, troopInfo));
        BattleData battleData = battle.getCurrentBattleData();
        battleData.marchingTroops = troopDataList;
        battle.setFirstAttackerId(troopInfo.getUserId());
        battleData.attacker = battle.getFirstAttackerId();
        battleData.defender = battle.getFirstDefenderId();
        if (GlobalConf.instance.getAttackRangeRate() != 0d) {
            battleData.attackRangeRate = GlobalConf.instance.getAttackRangeRate();
        }

        RPCBattleFight.Response response = BattleService.instance.fight(battleData, 0);
        battle.setFinalBattleData(response.finalBattleData);
        BattleResult battleResult = BattleResultService.instance.processBattle(battle);
        List<Long> watcherIdself = Lists.newArrayList();
        watcherIdself.add(troopInfo.getUserId());
//        CrossOptimizeManager.sendQuickFightBattleResultMessage(watcherIdself, battle.getFirstAttackerTroopId(), mapNode, battleResult.isAttackerWin);
        if (battleResult.isAttackerWin) {
            int staminaCost = GlobalConf.instance.getEventMonsterCost();
        	troopInfo.setUsedStamina(Math.max(troopInfo.getUsedStamina() - staminaCost, 0));
        	troopInfo.setUsedUraniumMonsterItem(Math.max(troopInfo.getUsedUraniumMonsterItem() - 1, 0));
        }
        TroopService.instance.update(troopInfo);
        Mails.sendAttackUraniumMonsterMail(mapNode, battleResult);
        LoggerService.debug("fightUraniumMonster user:{} attackWin:{} left stamina:{} left item:{}", troopInfo.getUserId(), battleResult.isAttackerWin, troopInfo.getUsedStamina(),
                troopInfo.getUsedUraniumMonsterItem());
        return battleResult.isAttackerWin;
    }
}
