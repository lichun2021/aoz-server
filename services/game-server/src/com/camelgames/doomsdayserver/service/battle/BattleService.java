package com.camelgames.doomsdayserver.service.battle;

import com.alibaba.fastjson.JSON;
import com.camelgames.doomsdayserver.CrossOptimizeManager;
import com.camelgames.doomsdayserver.GameEnums.BattleFieldPosition;
import com.camelgames.doomsdayserver.GameEnums.BattleType;
import com.camelgames.doomsdayserver.GameEnums.CityBattleRole;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceBossNpcInfo;
import com.camelgames.doomsdayserver.bean.AllianceBuildingInfo;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.doomsdayserver.bean.PveChapterNodeInfo;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.Titan;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserPveChapter;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.NpcConf;
import com.camelgames.doomsdayserver.configs.NpcConfManager;
import com.camelgames.doomsdayserver.configs.PveConf.PveLevelConf;
import com.camelgames.doomsdayserver.configs.PveConfManager;
import com.camelgames.doomsdayserver.configs.SummonMonsterRewardConf;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.lua.server.JavaBattleEngineWrapper;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleArmyData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleRetreatUser;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopWarriorData;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCBattleFight;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRetreatBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCWatchBattle;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.rpc.impl.TestHandler;
import com.camelgames.doomsdayserver.schedule.BattleFightEvent;
import com.camelgames.doomsdayserver.schedule.FinishBattleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.FighterService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.service.TitanService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.UserProtectService;
import com.camelgames.doomsdayserver.service.UserPveChapterService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.service.activity.ActivityMonsterManager;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.WaterMonsterActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceBossService;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuildingService;
import com.camelgames.doomsdayserver.service.alliance.AllianceRallyService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.alliance.AllianceSummonService;
import com.camelgames.doomsdayserver.spacewar.SpaceWarService;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalRobService;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalService;
import com.camelgames.doomsdayserver.world.ActivityNPCNode;
import com.camelgames.doomsdayserver.world.AllianceCarnivalCityNode;
import com.camelgames.doomsdayserver.world.AllianceMapNode;
import com.camelgames.doomsdayserver.world.Battle;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.MapNodeTroopManager;
import com.camelgames.doomsdayserver.world.MarchingTroop;
import com.camelgames.doomsdayserver.world.MarchingTroopManager;
import com.camelgames.doomsdayserver.world.PveChapterNode;
import com.camelgames.doomsdayserver.world.SummonMonsterNode;
import com.camelgames.doomsdayserver.world.WaterMonsterNode;
import com.camelgames.doomsdayserver.world.WorldAllianceBossNpc;
import com.camelgames.doomsdayserver.world.WorldAllianceBossNpcManager;
import com.camelgames.doomsdayserver.world.WorldBattleManager;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCError;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

public class BattleService {
    public static BattleService instance;
    int formationUnitCol = 5;
    int formationUnitRow = 5;
    float formationUnitXGap = 0.5f;
    float formationUnitYGap = 0.5f;
    int battleFieldWidth = 60;
    int battleFieldHeight = 80;
    GameStorageManager storageManager;

    BattleEngineWrapper engineWrapper = new BattleEngineWrapper();


    public BattleService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public <T extends EntryObject> void create(T t) {
        this.storageManager.create(t);
    }

    public <T extends EntryObject> void delete(T t) {
        this.storageManager.delete(t);
    }

    public <T extends EntryObject> void update(T t) {
        this.storageManager.update(t);
    }

    public void joinBattle(TroopInfo troopInfo, MapNode mapNode) {
        List<TroopInfo> troops = new ArrayList<TroopInfo>();
        troops.add(troopInfo);
        if (troopInfo.isRallyLeader()) {
            troops.addAll(AllianceRallyService.instance.getPartnerTroops(troopInfo));
        }

        joinBattle(troops, mapNode,null);
    }

    public void joinBattle(List<TroopInfo> troopInfos, MapNode mapNode,List<Long> watingAttackRemovedTroopIds) {
        Battle battle = WorldBattleManager.getInstance().getBattleWrite(mapNode.getBattleId());
        boolean needFight = false;
        for (TroopInfo troopInfo : troopInfos) {
            if (battle.getCurrentJoinedTroopIds().contains(troopInfo.getId())) {
                LoggerService.debug("ignore joined troop in joinBattle {} user {} node {}", troopInfo.getId(), troopInfo.getUserId(), mapNode.getId());
                continue;
            }
            needFight = true;
            if (battle.getCurrentJoinedTroopIds().isEmpty() && troopInfo.getEndMarchTime() > battle.getStartTime()) { // 修正到达时间有误差导致快速战斗无法获取进攻方部队的问题
                LoggerService.info("troop {} end march time < battle start time", troopInfo.getId());
                troopInfo.setEndMarchTime(battle.getStartTime());
                TroopService.instance.update(troopInfo);
            }
            MapNodeTroopManager.removeWaitingAttackTroop(mapNode.getId(), troopInfo.getId(),watingAttackRemovedTroopIds);
            if (BattleService.instance.isEnemy(troopInfo, mapNode)) {
                if (battle.getFirstAttackerId() == UserInfo.NO_USER) {
                    battle.setFirstAttackerId(troopInfo.getUserId());
                    if(mapNode.isSuperCarnivalCity()) {
                    	LoggerService.debug("joinBattle troopUser:{},nodeUser:{},isEnemy:{},FirstAttackerId:{}",troopInfo.getUserId(),mapNode.getUserId(),BattleService.instance.isEnemy(troopInfo, mapNode),battle.getFirstAttackerId());
                    }
                    battle.setFirstAttackerTroopId(troopInfo.getId());
                    long lastPathNode = troopInfo.getLastPathNode();
                    battle.setFirstAttackerPosX(MapNode.idToX(lastPathNode));
                    battle.setFirstAttackerPosY(MapNode.idToY(lastPathNode));
                    if (troopInfo.isRallyTroop()) {
                        battle.setType(BattleType.rally);
                    } else if (troopInfo.getMarchType() == MarchType.allianceNpc) {
                        battle.setType(BattleType.allianceBoss);
                    } else {
                        if (mapNode.isActivityNpc()) {
                            battle.setType(BattleType.activityMonster);
                        } else if (mapNode.isNpc5()) {
                            battle.setType(BattleType.WaterMonster);
                        } else if (mapNode.isSummonMonster()) {
                            battle.setType(BattleType.SummonMonster);
                        } else if (mapNode.isPveChapterNode()) {
                            battle.setType(BattleType.PveChapter);
                            int chapterGid = UserPveChapterService.instance.attackGid(troopInfo.getUserId());
                            battle.setPveGid(chapterGid);
                        }
                    }

                } else if (isEnemy(troopInfo.getUserId(), battle.getFirstAttackerId())) {
                    throw RPCExceptions.unknow();
                }
            }
        }
        if (needFight) {
            battle.update();
            fight(battle,watingAttackRemovedTroopIds);
        }
    }

    public void waitBattle(TroopInfo troopInfo) {
        waitBattle(Lists.newArrayList(troopInfo));
    }

    public void waitBattle(List<TroopInfo> troopInfos) {
        for (TroopInfo troopInfo : troopInfos) {
            TroopService.instance.setTroopStatus(troopInfo, TroopStatus.waitingAttack);
            TroopService.instance.addWaitingAttackTroopInNode(troopInfo);
        }
    }

    public RPCWatchBattle.Response watchBattle(long watcherUserId, MapNode cityNode) {
        Battle battle = WorldBattleManager.getInstance().getBattleRead(cityNode.getBattleId());
        if (battle == null) {
            cityNode = MapNodeManager.getInstance().getMapNodeWrite(cityNode.getId());
            cityNode.setInBattle(false);
            cityNode.update();
            LoggerService.error("watchBattle, set MapeNode in battle false! watch user {}, mapNode {}", watcherUserId, cityNode.getId());
            return null;
        } else {
            WorldBattleManager.getInstance().addWatcher(cityNode.getBattleId(), watcherUserId);
            WorldUser user = WorldUserManager.getInstance().getUserWrite(watcherUserId);
            user.addWatchBattleId(battle.getId());
            user.update();
            synchronized (battle.getSynchronizedObj()) {
                RPCWatchBattle.Response ret = WorldBattleManager.getInstance().getWatchBattleCache(battle.getId());
                if (ret == null || Time.nowInt() - ret.createTime > 2) {
                    ret = new RPCWatchBattle.Response();
                    ret.battleData = battle.getCurrentBattleData().copy();

                    //TODO: 临时的修改，保证功能可以使用，实际中还要做很多调整，zhanghua 2018.1.29
                    ret.battleData.marchingTroops.addAll(0, ret.battleData.joinedTroopDataList);
                    ret.battleData.joinedTroopDataList = null;

                    //                ret.battleData.marchingTroops = getArmyDataList(cityNode);
                    ret.battleData.retreatUsers = new ArrayList<BattleRetreatUser>();
                    for (BattleRetreatUser retreatedUser : battle.getRetreatUsers()) {
                        if (!ret.battleData.retreatedUserSoldiers.containsKey(retreatedUser.userId)) {
                            ret.battleData.retreatUsers.add(retreatedUser);
                        }
                    }

                    ret.battleData.users = this.getBattleUserList(battle.getCurrentJoinedTroopDataList(), battle, cityNode);
                    ret.battleData.skipFrame = (int) (((Time.nowLong() - battle.getStartTime()) / ConstantConfig.battle_frame_time)
                            - battle.getCurrentBattleData().snapData.frameCount);

                    ret.battleData.attacker = battle.getFirstAttackerId();
                    ret.battleData.attackerLastPathX = battle.getFirstAttackerPosX();
                    ret.battleData.attackerLastPathY = battle.getFirstAttackerPosY();

                    ret.battleData.defender = battle.getFirstDefenderId();
                    ret.battleData.setArmySourceId();
                    ret.x = MapNode.idToX(cityNode.getId());
                    ret.y = MapNode.idToY(cityNode.getId());
                    ret.createTime = Time.nowInt();
                    ViewService.instance.fillResponseMessage(ret);
                    WorldBattleManager.getInstance().setWatchBattleCache(battle.getId(), ret);
                    LoggerService.debug("set watchbattle cache {} {}", battle.getId(), watcherUserId);
                } else {
                    LoggerService.debug("reuse watchbattle cache {} {}", battle.getId(), watcherUserId);
                }
                WorldMessageManager.instance.send(watcherUserId, ret);
                return ret;
            }
        }
    }

    public Battle startBattle(MapNode mapNode) {
        mapNode = MapNodeManager.getInstance().getMapNodeWrite(mapNode.getId());
        long startTime = Time.nowLong();
        Battle battle = mapNode.createBattle();
        battle.setStartTime(startTime);
        battle.setInitRandomSeed((int) (startTime % (30 * 24 * 3600) + battle.hashCode()));
        battle.setCurrentBattleData(this.createInitBattleData(mapNode, battle));
        battle.setFirstDefenderId(mapNode.getUserId());
        battle.create();
        mapNode.setInBattle(true);
        mapNode.update();

        if (mapNode.isCity()) {
            TroopService.instance.createCityDefenceTroop(mapNode);
        }

        if (!mapNode.isHighEnergeOreNode()) { //高能矿的逻辑和其他节点不同，一个节点可以有不同的人来采，这一块等有pvp逻辑以后再做修改，可能需要有一个单独的函数
            for (TroopInfo troopInfo : TroopService.instance.getDefendTroopList(mapNode.getId())) {
                TroopService.instance.setTroopStatus(troopInfo, TroopStatus.battle);
            }
        }
        LoggerService.debug("battle {} started", battle.getId());
        return battle;
    }

    public Map<Long, ViewUserSimple> getBattleUserList(List<BattleTroopData> armies, Battle battle, MapNode node) {
        Map<Long, ViewUserSimple> ret = new HashMap<Long, ViewUserSimple>();
        boolean optimize = SystemConfigService.instance.isWatchBattleOptimize();
        for (BattleTroopData army : armies) {
            long userId = army.userId;
            ViewUserSimple view = null;
            if (optimize && army.userView != null) {
                view = army.userView;
            } else {
                TroopInfo troopInfo = TroopService.instance.getTroopInfo(army.userId, army.troopId);
                if (userId == UserInfo.NPC_USER) {
                    if (battle.isActivityMonster() || battle.isWaterMonster() || battle.isSummonMonster() || battle.isPveChapter()) {
                        view = army.userView;
                    } else {
                        view = ViewService.instance.createNpcView(userId);
                        view.x = MapNode.idToX(troopInfo.getFromNodeId());
                        view.y = MapNode.idToY(troopInfo.getFromNodeId());
                        view.armySourceId = army.armySourceId;
                        view.name = army.userView.name;
                    }
                } else {
                    view = ViewService.instance.createBattleUserView(userId, getCityBattleRole(node, troopInfo.getUserId()), battle.isPVP(), troopInfo.getFighterId());
                }
            }
            ret.put(army.userId, view);
        }
        return ret;
    }

    private List<BattleTroopData> getArmyDataList(MapNode mapNode, List<Long> watingAttackRemovedTroopIds) {
        Battle battle = WorldBattleManager.getInstance().getBattleRead(mapNode.getBattleId());

        List<BattleTroopData> ret = new ArrayList<BattleTroopData>();
        List<TroopInfo> troopInfos = new ArrayList<TroopInfo>();
        for (TroopInfo troopInfo : TroopService.instance.getDefendTroopList(mapNode.getId())) {
            if (!battle.getCurrentJoinedTroopIds().contains(troopInfo.getId())) {
                troopInfos.add(troopInfo);
            }
        }
        GameUtility.randomSort(troopInfos);
        LoggerService.debug("get army list, node {}, marching troop {}", new Object[] { mapNode.getId(), JsonUtils.toString(mapNode.getMarchingTroops()) });
        
        /**
         * 等待队列中部队的移出顺序和行军部队到达时间顺序有关
         * 
         * 玩家 6548896
         * 
         * 部队750(354001750178) 不卡 参与战斗 83573400009
         * 
         * 部队780(354001780178) 卡 未参与战斗
         * 
         * 看到的情况是两支部队到达顺序
         * 
         * 750 到达,进入等待队列
         * 
         * 780 到达,进入等待队列
         * 
         * 510 到达,进入等待队列, 等待队列顺序:510,780,750
         * 
         * 510 从等待队列移除,780 从等待队列移除,750 仍在等待队列中
         * 
         * 根据行军部队到达时间顺序判定部队是否可以加入战斗:510,750,780 (510排在第一位的原因是首个从等待队列中移出的玩家)
         * 
         * 接下来的判定顺序是:
         * 
         * 判定 750 可以加入战斗 83573400008
         * 
         * 判定 780 不可以加入战斗 83573400008 (750,780属于同一个用户)
         * 
         * 判定 750 在等待队列中,不可以加入战斗 83573400008
         * 
         * 所以部队 750,780 都未参与战斗 83573400008
         */
        
        List<TroopInfo> marchingTroopsA = Lists.newArrayList(); // 已经从watingAttack中移出的marchingTroopsA
        List<TroopInfo> marchingTroopsB = Lists.newArrayList(); // 未从watingAttack中移出的marchingTroopsB
        
        for (long troopId : mapNode.getMarchingTroops().keySet()) {
            TroopInfo troopInfo = TroopService.instance.getTroopInfo(mapNode.getMarchingTroops().get(troopId), troopId);
            if (troopInfo != null) {
                if (troopInfo.canJoinPVPBattle()) {
                	if (ConstantConfig.server_id <= 1000000) {
                        if (watingAttackRemovedTroopIds != null && watingAttackRemovedTroopIds.contains(troopInfo.getId())) {
                            marchingTroopsA.add(troopInfo);
                        } else {
                            marchingTroopsB.add(troopInfo);
                        }
                    } else {
                        marchingTroopsB.add(troopInfo);
                    }
                }
            } else {
                LoggerService.debug("troop {} not found in getArmyDataList ", troopId);
            }
        }
        Collections.sort(marchingTroopsA, new Comparator<TroopInfo>() {
            @Override
            public int compare(TroopInfo o1, TroopInfo o2) {
                return Long.compare(o1.getEndMarchTime(), o2.getEndMarchTime());
            }
        });
        
        Collections.sort(marchingTroopsB, new Comparator<TroopInfo>() {
            @Override
            public int compare(TroopInfo o1, TroopInfo o2) {
                return Long.compare(o1.getEndMarchTime(), o2.getEndMarchTime());
            }
        });
        List<TroopInfo> marchingTroops = new ArrayList<TroopInfo>();
        marchingTroops.addAll(marchingTroopsA);
        marchingTroops.addAll(marchingTroopsB);

        Map<Long, Long> tidUidLog = Maps.newLinkedHashMap();
        for (TroopInfo troopInfo : marchingTroops) {
            tidUidLog.put(troopInfo.getId(), troopInfo.getUserId());
        }
        
        LoggerService.debug("get army list, node {}, marching troop {}", new Object[] { mapNode.getId(), JsonUtils.toString(tidUidLog) });

        for (TroopInfo troopInfo : marchingTroops) {
            boolean canJoin = false;

            if (!battle.getCurrentJoinedTroopIds().contains(troopInfo.getId())) {
                if (troopInfo.getId() == battle.getFirstAttackerTroopId()) {
                    canJoin = true;
                } else if (troopInfo.getUserId() == mapNode.getUserId() && mapNode.isCity()) {
                    canJoin = true;
                } else {
                    boolean joined = false;
                    for (TroopInfo joinedTroop : troopInfos) {
                        if (joinedTroop.getUserId() == troopInfo.getUserId()) {
                            joined = true;
                        }
                    }
                    for (BattleTroopData joinedTroop : battle.getCurrentJoinedTroopDataList()) {
                        if (joinedTroop.userId == troopInfo.getUserId()) {
                            joined = true;
                        }
                    }
                    if (mapNode.isSuperCarnivalCity()) {
                        if (isCarnivalCanJoin(troopInfo.getUserId(), mapNode.getUserId())) {
                            canJoin = !joined;
                        }
                    } else if (!isEnemy(troopInfo, mapNode)) {
                        canJoin = !joined;
                    }

                    if (!isEnemy(troopInfo.getUserId(), battle.getFirstAttackerId())) {
                        canJoin = !joined && !battle.isRallyBattle() && !troopInfo.isRallyTroop() && !mapNode.isPveChapterNode();
                    }
                }
            }
            if (canJoin) {
                troopInfos.add(troopInfo);
                if (troopInfo.isRallyLeader()) {
                    troopInfos.addAll(AllianceRallyService.instance.getPartnerTroops(troopInfo));
                }
            }
        }
        List<Long> excludeTroopId = new ArrayList<>();
        for (TroopInfo troopInfo : troopInfos) {
            if (mapNode.getWaitingAttackTroops().containsKey(troopInfo.getId())) {
                excludeTroopId.add(troopInfo.getId());
                if (troopInfo.isRallyTroop()) {
                    for (TroopInfo troop : AllianceRallyService.instance.getPartnerTroops(troopInfo)) {
                        excludeTroopId.add(troop.getId());
                    }
                }
            }
        }

        for (TroopInfo troopInfo : troopInfos) {
            if (!excludeTroopId.contains(troopInfo.getId())) {
                ret.add(this.buildBattleTroopData(battle, mapNode, troopInfo));
            }
        }

        Collections.sort(ret, new Comparator<BattleTroopData>() {
            @Override
            public int compare(BattleTroopData o1, BattleTroopData o2) {
                if (o1.arriveTime == o2.arriveTime) {
                    return 0;
                } else {
                    return o1.arriveTime > o2.arriveTime ? 1 : -1;
                }
            }
        });

        if (mapNode.isActivityNpc()) {
            if (!battle.getCurrentJoinedTroopIds().contains(TroopInfo.NPC_TROOP_ID)) {
                ret.addAll(NpcService.instance.getActivityMonsterTroopDataByNode(mapNode));
            }
        }
        if (mapNode.isNpc5()) {
            if (!battle.getCurrentJoinedTroopIds().contains(TroopInfo.NPC_TROOP_ID)) {
                ret.addAll(NpcService.instance.getWaterMonsterTroopDataByNode(mapNode));
            }
        }
        //        if (mapNode.isSummonMonster()) {
        //            if (!battle.getCurrentJoinedTroopIds().contains(TroopInfo.NPC_TROOP_ID)) {
        //                ret.addAll(NpcService.instance.getSummonMonsterTroopDatabyNode(mapNode));
        //            }
        //        }
        if (mapNode.isPveChapterNode()) {
            if (!battle.getCurrentJoinedTroopIds().contains(TroopInfo.NPC_TROOP_ID)) {
                ret.addAll(NpcService.instance.getPveChapterTroopDataByNode(mapNode, battle.getPveGid()));
            }
        }
        return ret;
    }

    public BattleTroopData buildBattleTroopDataInSpeedUp(Battle battle, TroopInfo troopInfo) {
        int arrivedFrame = (int) Math.max(0, ((troopInfo.getEndMarchTime() - battle.getStartTime()) / ConstantConfig.battle_frame_time));
        BattleTroopData troopData = new BattleTroopData();
        troopData.arriveFrame = arrivedFrame;
        troopData.troopId = troopInfo.getId();
        troopData.speedupData = true;
        troopData.userId = troopInfo.getUserId();
        return troopData;
    }

    public BattleTroopData buildBattleTroopData(Battle battle, MapNode mapNode, TroopInfo troopInfo) {
        int armyId = getArmyId(battle.getCurrentBattleData(), troopInfo);
        long arrivedTime = troopInfo.getEndMarchTime();
        int arrivedFrame = (int) Math.max(0, ((troopInfo.getEndMarchTime() - battle.getStartTime()) / ConstantConfig.battle_frame_time));
        if (troopInfo.getMarchType() == MarchType.allianceNpc) {
            long armySourceId = UserInfo.NPC_USER;
            BattleTroopData troopData = new BattleTroopData();
            troopData.troopId = troopInfo.getId();
            troopData.userId = troopInfo.getUserId();
            troopData.armyId = armyId;
            troopData.armySourceId = armySourceId;
            troopData.arriveTime = arrivedTime;
            troopData.arriveFrame = arrivedFrame;
            troopData.isAttack = true;
            BattleFieldPosition pos = isEnemy(troopInfo, mapNode) ? BattleFieldPosition.bottom : BattleFieldPosition.top;
            AllianceBossNpcInfo npcInfo = AllianceBossService.instance.getAllianceBossNpc(troopInfo.getAllianceBossId());
            TroopFormation formation = TroopFormation.createFloatNpcFormation(troopInfo.getUserId(), npcInfo.getSoldiers());
            formation.buildData(troopData, pos);
            troopData.userView = ViewService.instance.createNpcBattleView(npcInfo, troopData,
                    AllianceBossService.instance.createNpcTechData(npcInfo.getGlobalStateId(), npcInfo.getWave()));
            return troopData;
        } else {
            TroopFormation formation = new TroopFormation(troopInfo.getUserId(), troopInfo.getSoldiers(), troopInfo.isRallyTroop());
            WorldUser user = WorldUserManager.getInstance().getUserRead(troopInfo.getUserId());
            long armySourceId = user.getBattleArmySourceId();
            BattleTroopData troopData = new BattleTroopData();
            troopData.troopId = troopInfo.getId();
            troopData.userId = troopInfo.getUserId();
            troopData.userView = ViewService.instance.createBattleUserView(troopInfo.getUserId(), getCityBattleRole(mapNode, troopInfo.getUserId()),
                    battle.isPVP(), troopInfo.getFighterId());
            if (battle.needTitanPveRatio()) {
                troopData.userView.titanPveRatio = this.computeTitanPveRatio(troopInfo.getUserId());
            }
            if (battle.needFighterPveRatio()) {
                troopData.userView.fighterPveRatio = this.computeFighterPveRatio(troopInfo.getUserId());
            }
            if(getCityBattleRole(mapNode, troopInfo.getUserId()) == CityBattleRole.attacker) {
            	double reduce = TitanService.instance.getTitanBattleReduce(troopInfo.getSoldiers(), troopInfo.getUserId());
            	if(reduce > 0) {
            		troopData.userView.titanBattleReduce = reduce;
            	}
                reduce = FighterService.instance.getFighterBattleReduce(troopInfo.getSoldiers(), troopInfo.getUserId());
                if (reduce > 0) {
                    troopData.userView.fighterBattleReduce = reduce;
                }
            }
            if (battle.isPVP()) {
                double reduce = TitanService.instance.getTitanPopReduce(troopInfo.getSoldiers());
                if (reduce > 0) {
                    troopData.userView.titanBattlePopReduce = reduce;
                }
            }
            troopData.armyId = armyId;
            troopData.armySourceId = armySourceId;
            troopData.arriveTime = arrivedTime;
            troopData.arriveFrame = arrivedFrame;
            troopData.isAttack = isEnemy(troopInfo, mapNode);
            BattleFieldPosition pos = isEnemy(troopInfo, mapNode) ? BattleFieldPosition.bottom : BattleFieldPosition.top;
            formation.buildData(troopData, pos);
            return troopData;
        }
    }

    private CityBattleRole getCityBattleRole(MapNode mapNode, long troopUserId) {
        if (mapNode.isCity()) {
            if (mapNode.getUserId() == troopUserId) {
                return CityBattleRole.defenceSelf;
            } else {
                if (isEnemy(mapNode.getUserId(), troopUserId)) {
                    return CityBattleRole.attacker;
                } else {
                    return CityBattleRole.none;
                }
            }
        } else if (mapNode.isWorldBoss()) {
            return CityBattleRole.attackWorldBoss;
        } else {
            return CityBattleRole.none;
        }
    }

    public void fight(Battle battle,List<Long> watingAttackRemovedTroopIds) {
        battle = WorldBattleManager.getInstance().getBattleWrite(battle.getId());
        MapNode mapNode = MapNodeManager.getInstance().getMapNodeWrite(battle.getNodeId());
        if (!mapNode.isInBattle() || mapNode.getBattleId() != battle.getId()) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        if (battle.isQuickFight() && battle.getFinishCounter() > 0) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError); // 快速战斗只打一次
        }
        List<BattleTroopData> joinedTroopData = battle.getCurrentJoinedTroopDataList();
        List<BattleTroopData> marchingTroopData = getArmyDataList(mapNode, watingAttackRemovedTroopIds);
        List<BattleTroopData> troopDataList = new ArrayList<BattleTroopData>();
        troopDataList.addAll(joinedTroopData);
        troopDataList.addAll(marchingTroopData);
        BattleData battleData = BattleService.instance.createInitBattleData(mapNode, battle);
        battleData.marchingTroops = troopDataList;
        battleData.retreatUsers = battle.getRetreatUsers();

        boolean firstFight = battle.getFinalBattleData() == null;
        boolean quickFight = checkQuickFight(battle, troopDataList);

        if (firstFight) {
            // 联盟boss战没有快速战斗
            battle.setQuickFight(quickFight);
            if (quickFight) {
                for (int i = troopDataList.size() - 1; i >= 0; i--) {
                    BattleTroopData troopDataItem = troopDataList.get(i);
                    if (troopDataItem.arriveTime > battle.getStartTime()) { // 没到的部队不参与快速战斗
                        troopDataList.remove(i);
                    }
                }
            }
        }

        battleData.marchingTroops = troopDataList;
        int fightTime = (int) (Time.nowLong() - battle.getStartTime());
        battleData.attacker = battle.getFirstAttackerId();
        battleData.attackerLastPathX = battle.getFirstAttackerPosX();
        battleData.attackerLastPathY = battle.getFirstAttackerPosY();
        battleData.defender = battle.getFirstDefenderId();
        if (battle.isPVP() && GlobalConf.instance.getPvpDamageRate() != 0) {
            battleData.pvpDamageRate = GlobalConf.instance.getPvpDamageRate();
        }

        RPCBattleFight.Response response = fight(battleData, fightTime);
        battle.setTotalTime((int) (response.totalTime));
        battle.setCurrentBattleData(response.battleData);
        battle.setFinalBattleData(response.finalBattleData);
        battle.update();
        for (TroopInfo joinedTroop : getBattleJoinedTroopList(battle.getCurrentBattleData())) {
            if (joinedTroop.getStatus() != TroopStatus.battle) {
                TroopService.instance.setTroopStatus(joinedTroop, TroopStatus.battle);
            }
            joinedTroop.setEndBattleTime(battle.getFinishTime());
            TroopService.instance.update(joinedTroop);
        }

        // bug 集结部队到达目标节点后开始战斗,参与集结的部队显示倒计时为00:00
        for (TroopInfo joinedTroop : getBattleJoinedTroopList(battle.getCurrentBattleData())) {
            if (joinedTroop.isRallyLeader()) {
                for (TroopInfo partnerTroop : AllianceRallyService.instance.getPartnerTroops(joinedTroop)) {
                    CommonResponse.addUpdateView(partnerTroop.getUserId(), ViewService.instance.createRallyTroopView(joinedTroop));
                }
            }
        }

        FinishBattleEvent event = null;
        if (quickFight) {
            event = new FinishBattleEvent(battle, 0);
        } else {
            event = new FinishBattleEvent(battle);
        }
        ScheduleEventManager.instance.submit(event);

    }

    public List<TroopInfo> getBattleJoinedTroopList(BattleData battleData) {
        List<TroopInfo> ret = new ArrayList<TroopInfo>();
        for (BattleTroopData troopData : battleData.joinedTroopDataList) {
            if (troopData.troopId == TroopInfo.NPC_TROOP_ID) {
                continue;
            }
            TroopInfo joinedTroop = TroopService.instance.getTroopInfo(troopData.userId, troopData.troopId);
            if (joinedTroop == null) {
                LoggerService.debug("fight error troopId:{} is null, battleId:{}", troopData.troopId, battleData.id);
            } else {
                ret.add(joinedTroop);
            }
        }
        return ret;
    }

    private boolean checkQuickFight(Battle battle, List<BattleTroopData> troopDataList) {
        long mapNodeId = battle.getNodeId();
        MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(mapNodeId);
        long attackerPower = 0;
        long defencerPower = 0;
        for (BattleTroopData troopData : troopDataList) {
            if ((troopData.userId == UserInfo.NPC_USER && battle.isActivityMonster()) || (troopData.userId == UserInfo.NPC_USER && battle.isWaterMonster()) || (troopData.userId == UserInfo.NPC_USER
                    && battle.isSummonMonster()) || (troopData.userId == UserInfo.NPC_USER && battle.isPveChapter())) {
                Map<Integer, Double> npcWarriorMap = new HashMap<Integer, Double>();
                for (BattleTroopWarriorData d : troopData.warriors) {
                    npcWarriorMap.putAll(d.soldiers);
                }
                defencerPower += WarriorConfManager.getInstance().getWarriorPowerDouble(npcWarriorMap);
            } else {
                TroopInfo troopInfo = TroopService.instance.getTroopInfo(troopData.userId, troopData.troopId);
                if(troopInfo == null) {
                	LoggerService.debug("checkQuickFight troop null user:{},troop:{}",troopData.userId,troopData.troopId);
                }
                if (troopData.arriveTime <= battle.getStartTime()) {
                    int power = WarriorConfManager.getInstance().getWarriorPower(troopInfo.getSoldiers());

                    if (this.isEnemy(troopInfo, mapNode)) {
                        attackerPower += power;
                    } else {
                        defencerPower += power;
                    }
                }
            }
        }
        return (attackerPower > defencerPower * ConstantConfig.quick_fight_power_rate && defencerPower < ConstantConfig.quick_fight_min_power) || (defencerPower > attackerPower
                * ConstantConfig.quick_fight_power_rate && attackerPower < ConstantConfig.quick_fight_min_power);
    }

    private int getArmyId(BattleData initBattleData, TroopInfo troopInfo) {
        UserInfo user = AccountService.instance.getUserInfo(troopInfo.getUserId());
        int armyId = -1;
        for (BattleArmyData armyData : initBattleData.snapData.armies) {
            if (user.hasAlliance() && armyData.getSourceId() == user.getAllianceId()) {
                armyId = armyData.getId();
                break;
            }
        }
        return armyId;
    }

    public RPCBattleFight.Response fight(BattleData battleData, int fightTime) {
        try {
            RPCBattleFight.Request request = new RPCBattleFight.Request();
            battleData.setArmySourceId();
            request.battleData = battleData;
            request.fightTime = fightTime;
            if (SystemConfigService.instance.enableDebugBattleEngineTest()) {
                request.debugScore = true;
            }
            long time = Time.nowLong();
            GameUtility.saveMessageBase(request,
                    GameUtility.getBattleLogPath(time) + "/battle" + battleData.id + "." + Time.nowLong() + ".request");
            boolean javaBattleEngine = (battleData.isPVP() && SystemConfigService.instance.isOpenJavaBattleEngineInNormalPvP())
                    || (!battleData.isPVP() && SystemConfigService.instance.isOpenJavaBattleEngineInAlliancePve());
            RPCBattleFight.Response response = javaBattleEngine ? JavaBattleEngineWrapper.processFightRequest(request)
                    : this.engineWrapper.processFightRequest(request);
            LoggerService.debug("fight request duration: {}, attack: {}, defence: {} , battletime: {}, troop count: {}",
                    Time.nowLong() - time, request.battleData.attackArmySourceId, request.battleData.defenceArmySourceId,
                    response.totalTime, response.finalBattleData.joinedTroopDataList.size());
            //LoggerService.debug("fight request duration: " + (Time.nowLong() - time) + ", response " + response.toString());
            //LoggerService.debug("fight request duration: " + (Time.nowLong() - time) + ", request " + request.toString());

            if (SystemConfigService.instance.enableDebugBattleEngineTest()) {
                RPCBattleFight.Response otherResponse = !javaBattleEngine ? JavaBattleEngineWrapper.processFightRequest(request)
                        : this.engineWrapper.processFightRequest(request);
                String compareResult = TestHandler.compareBattleResult(response, otherResponse);
                if (compareResult != null) {
                    RPCBattleFight.Response luaBattleResponse = javaBattleEngine ? otherResponse : response;
                    RPCBattleFight.Response javaBattleResponse = javaBattleEngine ? response : otherResponse;
                    if (!StringUtils.isEmpty(luaBattleResponse.scoreStr)) {
                        Map<Long, Map<Integer, List<Double>>> scores = TestHandler.parseBattleScoreStr(luaBattleResponse.scoreStr);
                        String compareScoreResultNew = TestHandler.compare(scores, javaBattleResponse.battleData.scores); //从Lua字符串中取出的scores,在某些机器上面Lua通过MessagePack转的数字可能有问题
                        if (compareScoreResultNew == null) {
                            LoggerService.debug("find battle {} score not same but msgpack string score is match!", battleData.id);
                            compareResult = null;
                        } else {
                            compareResult = "基于Msgpack字段比较结果:" + compareResult + "  基于Msgpack字符串比较结果:" + compareScoreResultNew;
                        }
                    }
                    if (compareResult != null) {
                        throw new RuntimeException("find java & lua diff!result=" + compareResult + ", battleId=" + battleData.id);
                    }
                }

                if (compareResult != null) {
                    throw new RuntimeException("find java & lua diff!result=" + compareResult + ", battleId=" + battleData.id);
                }
            }
            RequestContext.addBattleCost(Time.nowLong() - time);
            return response;
        } catch (Throwable e) {
            RuntimeException exception = new RuntimeException("battleID:" + battleData.id, e);
            throw exception;
        }
    }

    public RPCBattleFight.Response fightTowerPve(BattleData battleData, List<Integer> operations) {
        try {
            RPCBattleFight.Request request = new RPCBattleFight.Request();
            battleData.setArmySourceId();
            request.battleData = battleData;
            request.operations = operations;
            long time = Time.nowLong();
            GameUtility.saveMessageBase(request, GameUtility.getBattleLogPath(time) + "/battle" + battleData.id + "." + Time.nowLong() + ".request");
            RPCBattleFight.Response response = this.engineWrapper.processFightPveRequest(request);
            LoggerService.debug("fight request duration: " + (Time.nowLong() - time) + ", response " + response.toString());
            LoggerService.debug("fight request duration: " + (Time.nowLong() - time) + ", request " + request.toString());
            return response;
        } catch (Throwable e) {
            RuntimeException exception = new RuntimeException("battleid=" + battleData.id, e);
            throw exception;
        }
    }

    public void testFight(String name) {
        try {
            RPCBattleFight.Request request = GameUtility.getMessageBase(name, RPCBattleFight.Request.class);
            RPCBattleFight.Response response = this.engineWrapper.processFightRequest(request);
            LoggerService.debug("response " + response.toString());
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }
    }

    public BattleData createInitBattleData(MapNode mapNode, Battle battle) {
        BattleData data = new BattleData();
        data.snapData.timeNotCounted = 0;
        data.snapData.itemId = 0;
        data.snapData.frameCount = 0;
        data.snapData.startTime = battle.getStartTime();
        data.id = battle.getId();
        data.maxWarriorInBattle = ConstantConfig.max_warrior_in_battle;
        data.disableTech = false;
        //        data.disableTech = mapNode.isNpc1() || mapNode.isNpc4() || mapNode.isAllianceFlagInBossWar() || mapNode.isNpc6();
        return data;
    }

    public BattleReport getBattleReport(long id) {
        long realId = id / 10000;
        int serverId = (int) (id % 10000);
        JdbcDBTool dbTool = storageManager.getMysqlStorageProvider().getDbToolByServerId(serverId);
        if (dbTool != null) {
            return dbTool.get(BattleReport.class, realId);
        } else {
            return null;
        }
    }

    public void removeMarchingArmyToBattle(MapNode node, MarchingTroop marchingTroop) {
        TroopInfo troopInfo = TroopService.instance.getTroopInfo(marchingTroop.getUserId(), marchingTroop.getId());
        if (troopInfo.getStatus() == TroopStatus.battle) {
            throw RPCExceptions.unknow();
        }

        Battle battle = WorldBattleManager.getInstance().getBattleRead(node.getBattleId());
        if (battle == null) {
            LoggerService.error("removeMarchingArmyToBattle can not find battle!node={}", node.getId());
            return;
        }
        if (battle.getWatcherIds().size() > 0) {
            BattleService.instance.deleteMarchingArmyToBattleWatcher(node, marchingTroop.getId());
        }

        if (battle.willJoin(marchingTroop.getId())) {
            ScheduleEventManager.instance.submit(new BattleFightEvent(battle.getId(), 0));
        }
        WorldBattleManager.getInstance().setWatchBattleCache(battle.getId(), null);
    }

    public void addMarchingArmyToBattleWatcher(MapNode toNode, long troopId, boolean fullData) {
        Battle battle = WorldBattleManager.getInstance().getBattleRead(toNode.getBattleId());
        MarchingTroop troop = MarchingTroopManager.getInstance().getTroopRead(troopId);
        if (battle.getWatcherIds().size() > 0 && battle.getFinishTime() > troop.getEndMarchTime()) {
            TroopInfo troopInfo = TroopService.instance.getTroopInfo(troop.getUserId(), troop.getId());
            BattleTroopData armyData = null;
            if (fullData) {
                armyData = this.buildBattleTroopData(battle, toNode, troopInfo);
            } else {
                armyData = this.buildBattleTroopDataInSpeedUp(battle, troopInfo);
            }
            CrossOptimizeManager.sendAddMarchingTroopMessage(battle.getWatcherIds(), armyData, toNode);
        }
        WorldBattleManager.getInstance().setWatchBattleCache(battle.getId(), null);
    }

    public void deleteMarchingArmyToBattleWatcher(MapNode toNode, long troopId) {
        Battle battle = WorldBattleManager.getInstance().getBattleRead(toNode.getBattleId());
        MarchingTroop troop = MarchingTroopManager.getInstance().getTroopRead(troopId);
        if (battle.getWatcherIds().size() > 0 && battle.getFinishTime() > troop.getEndMarchTime()) {
            CrossOptimizeManager.sendDeelteMarchingTroopMessage(battle.getWatcherIds(), troop.getId(), battle.getId());
        }
        WorldBattleManager.getInstance().setWatchBattleCache(battle.getId(), null);
    }

    public boolean isEnemy(long user1Id, long user2Id) {
        if (user1Id == user2Id) {
            return false;
        }
        if (user1Id == UserInfo.NPC_USER || user2Id == UserInfo.NPC_USER) {
            return true;
        }
        if (user1Id == UserInfo.NO_USER || user2Id == UserInfo.NO_USER) {
            return false;
        }

        WorldUser user1 = WorldUserManager.getInstance().getUserRead(user1Id);
        WorldUser user2 = WorldUserManager.getInstance().getUserRead(user2Id);
        return !user1.hasAlliance() || !user2.hasAlliance() || user1.getAllianceId() != user2.getAllianceId();
    }
    
    public boolean isCarnivalEnemy(long user1Id, long user2Id) {
        if (user1Id == user2Id) {
            return false;
        }
        if (user1Id == UserInfo.NO_USER || user2Id == UserInfo.NO_USER) {
            return false;
        }

        WorldUser user1 = WorldUserManager.getInstance().getUserRead(user1Id);
        WorldUser user2 = WorldUserManager.getInstance().getUserRead(user2Id);
        return user1.getFromServerId() != user2.getFromServerId();
    }

    public boolean isEnemy(UserInfo user, MapNode node) {
        return isEnemy(user.getId(), node);
    }

    public boolean isEnemy(long userId, MapNode node) {
        if (userId == UserInfo.NPC_USER) {
            if (node.isNpc() || node.isActivityNpc() || node.isNpc5() || node.isNpc6() || node.isSummonMonster() || node.isPveChapterNode()) {
                return false;
            } else {
                return true;
            }
        }
        if (userId == UserInfo.NO_USER) {
            return false;
        }
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        if (user == null) {
            return false;
        }
        if (node.isAllianceNode() && !node.isSuperCarnivalCity()) {
            return user.getAllianceId() != ((AllianceMapNode) node).getAllianceId();
        } else {
            return isEnemy(userId, node.getUserId());
        }
    }

    public boolean isEnemy(TroopInfo troopInfo, MapNode mapNode) {
    	if(mapNode.isSuperCarnivalCity()) {
    		return isCarnivalEnemy(troopInfo,mapNode);
    	}else {
    		long userId = troopInfo.getUserId();
            if (userId == UserInfo.NPC_USER) {
                return isEnemy(userId, mapNode);
            } else {
                return isEnemy(troopInfo.getUserId(), mapNode);
            }
		}
        
    }

    public boolean isEnemy(TroopInfo troopInfo1, TroopInfo troopInfo2) {
        return isEnemy(troopInfo1.getUserId(), troopInfo2.getUserId());
    }

    public boolean isEnemy(UserInfo userInfo, AllianceInfo allianceInfo) {
        return !userInfo.hasAlliance() || allianceInfo == null || userInfo.getAllianceId() != allianceInfo.getId();
    }
    
    public boolean isCarnivalEnemy(TroopInfo troopInfo,MapNode mapNode) {
    	if(mapNode.getUserId() == UserInfo.NO_USER)
    		return false;
    	WorldUser worldUser = WorldUserManager.getInstance().getUserRead(troopInfo.getUserId());
		if(worldUser == null)
			return false;
		WorldUser nodeWorldUser = WorldUserManager.getInstance().getUserRead(mapNode.getUserId());
		if(nodeWorldUser == null)
			return false;
    	return worldUser.getFromServerId() != nodeWorldUser.getFromServerId();
    }
    
    public boolean isSameAlliance(TroopInfo troopInfo1, TroopInfo troopInfo2) {
    	long user1Id = troopInfo1.getUserId();
    	long user2Id = troopInfo2.getUserId();
    	if (user1Id == user2Id) {
            return false;
        }

        WorldUser user1 = WorldUserManager.getInstance().getUserRead(user1Id);
        WorldUser user2 = WorldUserManager.getInstance().getUserRead(user2Id);
        return user1.hasAlliance() && user2.hasAlliance() && user1.getAllianceId() == user2.getAllianceId();
    }
    
    public boolean isCarnivalCanJoin(long user1Id, long user2Id) {
    	UserInfo user1 = AccountService.instance.getUserInfo(user1Id);
    	UserInfo user2 = AccountService.instance.getUserInfo(user2Id);
        if (user1Id == user2Id) {
            return false;
        }
        if (user1Id == UserInfo.NO_USER || user2Id == UserInfo.NO_USER) {
            return false;
        }

        return user1.getAllianceId() == user2.getAllianceId();
    }
    
    public boolean isCarnivalCanJoin(long userId, AllianceCarnivalCityNode node) {
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        if (user == null) {
            return false;
        }
        return isCarnivalCanJoin(userId, node.getUserId());
    }

    public RPCRetreatBattle.Response startRetreatBattle(Battle battle, MapNode mapNode, long userId) {
        battle = WorldBattleManager.getInstance().getBattleWrite(battle.getId());
        for (BattleRetreatUser quitingUser : battle.getRetreatUsers()) {
            if (quitingUser.userId == userId) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }
        }
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        BattleRetreatUser retreatUser = new BattleRetreatUser();
        retreatUser.time = Time.nowLong() + ConstantConfig.battle_retreat_time * Time.Second;
        retreatUser.frame = (int) ((retreatUser.time - battle.getStartTime()) / ConstantConfig.battle_frame_time);
        retreatUser.userId = userId;
        retreatUser.armySourceId = user.getBattleArmySourceId();
        battle.addRetreatUser(retreatUser);
        battle.update();
        ScheduleEventManager.instance.submit(new BattleFightEvent(battle.getId(), retreatUser.time));
        List<Long> watchers = new ArrayList<Long>(battle.getWatcherIds());
        watchers.remove(userId);
        CrossOptimizeManager.sendRetreatBattleMessage(watchers, retreatUser, mapNode);
        return ViewService.instance.createRetreatBattleMessage(retreatUser, mapNode);
    }

    public void unwatchBattle(long userId, long battleId) {
        WorldUser user = WorldUserManager.getInstance().getUserWrite(userId);
        WorldBattleManager.getInstance().removeWatcher(battleId, userId);
        user.removeWatchBattleId(battleId);
        user.update();
    }

    public void unwatchAllBattle(long userId) {
        WorldUser user = WorldUserManager.getInstance().getUserWrite(userId);
        List<Long> battleIds = Lists.newArrayList(user.getWatchBattleIds());
        for (long battleId : battleIds) {
            unwatchBattle(userId, battleId);
        }
    }

    @Deprecated
    private boolean hasAttacking(MapNode node) {
        return hasAttacking(node, true);
    }

    /**
     * 判断针对节点是否有进攻部队，增加了是否排除联盟战争的标志位
     * 
     * 迁移到AllianceBattle里面，因为是一个纯AllianceBattle使用的函数
     * 
     * @param node
     * @param includeAllianceBoss
     * @return
     */
    @Deprecated
    private boolean hasAttacking(MapNode node, boolean includeAllianceBoss) {
        if (!node.getRallyingTroops().isEmpty()) {
            return true;
        }
        boolean isEmptyKingdomNode = node.getDefendTroops().isEmpty() && (node.isKingdomNode() || node.isKingdomTower() || node.isViceCityNode());
        if (isEmptyKingdomNode && !node.getMarchingTroops().isEmpty()) {
            return true;
        }

        AllianceMapNode allianceNode = null;
        if (node.isAllianceNode()) {
            allianceNode = (AllianceMapNode) node;
            if (allianceNode.hasAllianceBossInMarching() && includeAllianceBoss) {
                return true;
            }
        }

        for (long troopId : node.getMarchingTroops().keySet()) {
            Long userId = node.getMarchingTroops().get(troopId);
            if (isEnemy(userId, node)) {
                if (includeAllianceBoss) { //包含领地守卫战NPC
                    return true;
                } else if (allianceNode == null || !allianceNode.isAllianceFlagAndBossOpen()) { //节点不是联盟节点 或者当前不处于领地守卫战阶段
                    return true;
                } else if (userId != UserInfo.NO_USER && userId != UserInfo.NPC_USER) { //正常部队
                    return true;
                }
            }
        }
        return false;
    }


    private boolean hasUserTroop(List<TroopInfo> troops, long userId) {
        for (TroopInfo troop : troops) {
            if (troop.getUserId() == userId) {
                return true;
            }
        }
        return false;
    }

    public void startWaitingAttack(MapNode mapNode) {
        startWaitingAttack(mapNode, null);
    }

    public void startWaitingAttack(MapNode mapNode, Long battleId) {
        if (battleId != null) {
            LoggerService.debug("thread {} battleId {} waitingAttackTroops {}", Thread.currentThread().getName(), battleId, JSON.toJSONString(mapNode.getWaitingAttackTroops()));
        }
    	List<Long> watingAttackRemovedTroopIds = Lists.newArrayList();
        while (!mapNode.getWaitingAttackTroops().isEmpty()) {
            long firstTroopId = mapNode.getWaitingAttackTroops().keySet().iterator().next();
            long firstUserId = mapNode.getWaitingAttackTroops().get(firstTroopId);
            TroopInfo firstTroopInfo = TroopService.instance.getTroopInfo(firstUserId, firstTroopId);
            if (isEnemy(firstTroopInfo, mapNode)) {
                boolean isRallyAttack = firstTroopInfo.isRallyTroop();
                List<TroopInfo> attackTroops = new ArrayList<TroopInfo>();
                attackTroops.add(firstTroopInfo);
                for (long troopId : mapNode.getWaitingAttackTroops().keySet()) {
                    long userId = mapNode.getWaitingAttackTroops().get(troopId);
                    TroopInfo troopInfo = TroopService.instance.getTroopInfo(userId, troopId);
                    if (!isEnemy(troopInfo, firstTroopInfo) && !hasUserTroop(attackTroops, troopInfo.getUserId()) && !mapNode.isPveChapterNode()) {
                        if (!isRallyAttack && !troopInfo.isRallyTroop()) {
                            attackTroops.add(troopInfo);
                        }
                    }
                    if (!isEnemy(troopInfo, mapNode) && !mapNode.isPveChapterNode()) {
                        LoggerService.debug("addDefencingTroopInNode {} user_id {} battleId {} waitingAttackTroops{}:", troopInfo.getId(), troopInfo.getUserId(), battleId, JSON.toJSONString(mapNode.getWaitingAttackTroops()));
                        TroopService.instance.addDefencingTroopInNode(troopInfo);
                    }
                }
                BattleService.instance.startBattle(mapNode);
                BattleService.instance.joinBattle(attackTroops, mapNode,watingAttackRemovedTroopIds);
                break;
            } else {
            	 try {
                     TroopService.instance.enterNode(firstTroopInfo, mapNode);
                 } catch (Exception e) {
                    LoggerService.debug("troop {} user {} enter node {} failed after battle {} in startWaitingAttack", firstTroopInfo.getId(), firstTroopInfo.getUserId(), mapNode.getId(), battleId);
                    if (e instanceof RPCError) {
                        LoggerService.debug("troop " + firstTroopId + " user " + firstUserId + " enter node " + mapNode.getId()
                                + " failed after battle in startWaitingAttack", e);
                    } else {
                        LoggerService.error("troop " + firstTroopId + " user " + firstUserId + " enter node " + mapNode.getId()
                                + " failed after battle in startWaitingAttack", e);
                    }
                     TroopService.instance.withdraw(firstTroopInfo);
                 }
            }
        }
    }
    
    /**
              * 激战争夺殿的特殊处理
     * @param mapNode
     */
    public void startWaitingAttackCarnival(MapNode mapNode) {
    	List<Long> watingAttackRemovedTroopIds = Lists.newArrayList();
        while (!mapNode.getWaitingAttackTroops().isEmpty()) {
            long firstTroopId = mapNode.getWaitingAttackTroops().keySet().iterator().next();
            long firstUserId = mapNode.getWaitingAttackTroops().get(firstTroopId);
            TroopInfo firstTroopInfo = TroopService.instance.getTroopInfo(firstUserId, firstTroopId);
            if (isEnemy(firstTroopInfo, mapNode)) {
                boolean isRallyAttack = firstTroopInfo.isRallyTroop();
                List<TroopInfo> attackTroops = new ArrayList<TroopInfo>();
                attackTroops.add(firstTroopInfo);
                for (long troopId : mapNode.getWaitingAttackTroops().keySet()) {
                    long userId = mapNode.getWaitingAttackTroops().get(troopId);
                    TroopInfo troopInfo = TroopService.instance.getTroopInfo(userId, troopId);
                    if (isSameAlliance(troopInfo, firstTroopInfo) && !hasUserTroop(attackTroops, troopInfo.getUserId()) ) {
                        if (!isRallyAttack && !troopInfo.isRallyTroop()) {
                            attackTroops.add(troopInfo);
                        }
                    }
                }
                BattleService.instance.startBattle(mapNode);
                BattleService.instance.joinBattle(attackTroops, mapNode,watingAttackRemovedTroopIds);
                break;
            } else {
            	 boolean canEnter = SuperCarnivalRobService.instance.canEnterCarnivalCity(firstTroopInfo.getCrossCarnivalId(), firstTroopInfo.getUserId(),(AllianceCarnivalCityNode)mapNode);
            	 try {
            		 if(canEnter) {
            			 TroopService.instance.enterNode(firstTroopInfo, mapNode);
            		 }else {
            			 TroopService.instance.withdraw(firstTroopInfo);
					 }
                     
                 } catch (Exception e) {
                    LoggerService.debug("troop {} user {} enter node {} failed after battle in startWaitingAttack", firstTroopInfo.getId(),
                            firstTroopInfo.getUserId(), mapNode.getId());
                    if (e instanceof RPCError) {
                        LoggerService.debug("troop " + firstTroopId + " user " + firstUserId + " enter node " + mapNode.getId()
                                + " failed after battle in startWaitingAttack", e);
                    } else {
                        LoggerService.error("troop " + firstTroopId + " user " + firstUserId + " enter node " + mapNode.getId()
                                + " failed after battle in startWaitingAttack", e);
                    }
                    TroopService.instance.withdraw(firstTroopInfo);
                 }
            }
        }
    }

    public boolean needWaitBattle(TroopInfo troopInfo, MapNode mapNode) {
        if (mapNode.isInBattle()) {
            if (mapNode.isPveChapterNode()) {
                return true;
            }
            Battle battle = WorldBattleManager.getInstance().getBattleRead(mapNode.getBattleId());
            if (battle.getCurrentJoinedTroopIds().contains(troopInfo.getId())) {
                LoggerService.debug("ignore joined troop in needWaitBattle {} user {} node {}", troopInfo.getId(), troopInfo.getUserId(), mapNode.getId());
                return false;
            }
            if (battle.isQuickFight()) {
                return true;
            }
            
            if(troopInfo.isRallyTroop()) {
            	return true;
            }

            boolean canJoin = false;
            if (troopInfo.getId() == battle.getFirstAttackerTroopId()) {
                canJoin = true;
            } else if (troopInfo.getUserId() == mapNode.getUserId() && mapNode.isCity()) {
                canJoin = true;
            } else {
                boolean joined = false;
                for (BattleTroopData troopData : battle.getCurrentJoinedTroopDataList()) {
                    if (troopData.troopId == TroopInfo.NPC_TROOP_ID && mapNode.isActivityNpc()) {
                        // npc军队特殊处理
                        continue;
                    }
                    if (troopData.troopId == TroopInfo.NPC_TROOP_ID && mapNode.isNpc5()) {
                        continue;
                    }
                    if (troopData.troopId == TroopInfo.NPC_TROOP_ID && mapNode.isNpc6()) {
                        continue;
                    }
                    if (troopData.troopId == TroopInfo.NPC_TROOP_ID && mapNode.isSummonMonster()) {
                        continue;
                    }
                    if (troopData.troopId == TroopInfo.NPC_TROOP_ID && mapNode.isArtifactBoss()) {
                        continue;
                    }
                    TroopInfo joinedTroop = TroopService.instance.getTroopInfo(troopData.userId, troopData.troopId);
                    if (joinedTroop == null) {
                        LoggerService.error("troop {} not found in needWaitBattle", troopData.troopId);
                        continue;
                    }
                    if (joinedTroop.getUserId() == troopInfo.getUserId()) {
                        joined = true;
                    }
                }
                if (!isEnemy(troopInfo, mapNode) && !mapNode.isNpc5() && !mapNode.isNpc6()) {
                    canJoin = !joined;
                }
                
                if (!isEnemy(troopInfo.getUserId(), battle.getFirstAttackerId())) {
                    canJoin = !joined && !battle.isRallyBattle() && !troopInfo.isRallyTroop();
                }
//                LoggerService.debug("needWaitBattle troop:{},user:{},troopType:{},isEnemy:{},nodeUser:{},isEnemy2:{},firAttId:{},canJoin:{}",troopInfo.getId(),troopInfo.getUserId(),
//                		troopInfo.getMarchType(),isEnemy(troopInfo, mapNode),mapNode.getUserId(),isEnemy(troopInfo.getUserId(), battle.getFirstAttackerId()),battle.getFirstAttackerId(),canJoin);
            }
            if (canJoin) {
                if (troopInfo.getEndMarchTime() > battle.getFinishTime()) {
                    LoggerService.debug("arrived troop {} when battle {} is finished", troopInfo.getId(), battle.getId());
                    canJoin = false;
                }
            }
            return !canJoin;
        }
        return false;
    }
    
    /**
     * 激战争夺殿
     * @param troopInfo
     * @param mapNode
     * @return
     */
    public boolean needWaitBattleCarnival(TroopInfo troopInfo, AllianceCarnivalCityNode mapNode) {
        if (mapNode.isInBattle()) {
            Battle battle = WorldBattleManager.getInstance().getBattleRead(mapNode.getBattleId());
            if (battle.getCurrentJoinedTroopIds().contains(troopInfo.getId())) {
                LoggerService.debug("ignore joined troop in needWaitBattle {} user {} node {}", troopInfo.getId(), troopInfo.getUserId(), mapNode.getId());
                return false;
            }
            if (battle.isQuickFight()) {
                return true;
            }

            boolean canJoin = false;
            if (troopInfo.getId() == battle.getFirstAttackerTroopId()) {
                canJoin = true;
            } else {
                boolean joined = false;
                for (BattleTroopData troopData : battle.getCurrentJoinedTroopDataList()) {
                    TroopInfo joinedTroop = TroopService.instance.getTroopInfo(troopData.userId, troopData.troopId);
                    if (joinedTroop == null) {
                        LoggerService.error("troop {} not found in needWaitBattle", troopData.troopId);
                        continue;
                    }
                    if (joinedTroop.getUserId() == troopInfo.getUserId()) {
                        joined = true;
                    }
                }
                
                LoggerService.debug("needWaitBattleCarnival user:{},mapNodeUser:{},firstAttacker:{},joined:{}",troopInfo.getUserId(),mapNode.getUserId(),battle.getFirstAttackerId(),joined);
                LoggerService.debug("needWaitBattleCarnival isCarnivalCanJoin user:{},mapNodeUser:{},firstAttacker:{},canjoin11:{},canJoin22:{}",troopInfo.getUserId(),mapNode.getUserId(),battle.getFirstAttackerId(),isCarnivalCanJoin(troopInfo.getUserId(), mapNode),isCarnivalCanJoin(troopInfo.getUserId(), battle.getFirstAttackerId()));
                if (isCarnivalCanJoin(troopInfo.getUserId(), mapNode) ) {
                    canJoin = !joined;
                }
                if (isCarnivalCanJoin(troopInfo.getUserId(), battle.getFirstAttackerId())) {
                    canJoin = !joined;
                }
            }
            if (canJoin) {
                if (troopInfo.getEndMarchTime() > battle.getFinishTime()) {
                    LoggerService.debug("arrived troop {} when battle {} node :{} is finished", troopInfo.getId(), battle.getId(),mapNode.getId());
                    canJoin = false;
                }
            }
            return !canJoin;
        }
        return false;
    }

    public boolean isAttacking(TroopInfo troopInfo) {
        MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getToNodeId());
        return (isEnemy(troopInfo, mapNode) || troopInfo.isRallyTroop()) && !mapNode.isNpc();
    }

    public void addBattleTechEffectValue(UserInfo userInfo, Map<Integer, Integer> techEffects, TechEffectType type) {
        Integer value = CityService.instance.getUserEffectValue(userInfo, type);
        GameUtility.add(techEffects, type.id(), value);
    }

    public List<Integer> getCrossMineBattleEffects(long userId) {
        List<Integer> techs = getBattleEffects(userId, false, true);
        List<Integer> pvpBattleTechs = BattleService.instance.getPVPOnlyEffects(userId);
        techs.addAll(pvpBattleTechs);
        return techs;
    }

    public List<Integer> getBattleEffects(long userId, boolean inAlliBattle) {
        return getBattleEffects(userId, inAlliBattle, false);
    }
    /**
     * 
     * @param userId
     * @param inAlliBattle
     * @param crossTech
     *            : 是否考虑跨服科技加成
     * @return
     */
    public List<Integer> getBattleEffects(long userId, boolean inAlliBattle, boolean crossTech) {
        UserInfo userInfo = AccountService.instance.getUserInfo(userId);
        Map<Integer, Integer> effects = new HashMap<Integer, Integer>();

        for (TechEffectType type : TechEffectType.titanSpecialEffectTypes) {
            addBattleTechEffectValue(userInfo, effects, type);
        }
        for (TechEffectType type : TechEffectType.battleEffectTypes) {
            addBattleTechEffectValue(userInfo, effects, type);
        }
        int attValue = CityService.instance.getUserEffectValue(userInfo, TechEffectType.battleAtt);
        for (TechEffectType type : TechEffectType.attTypes) {
            GameUtility.add(effects, type.id(), attValue);
        }
        int defValue = CityService.instance.getUserEffectValue(userInfo, TechEffectType.battleDef);
        for (TechEffectType type : TechEffectType.defTypes) {
            GameUtility.add(effects, type.id(), defValue);
        }
        int hpValue = CityService.instance.getUserEffectValue(userInfo, TechEffectType.battleHp);
        for (TechEffectType type : TechEffectType.hpTypes) {
            GameUtility.add(effects, type.id(), hpValue);
        }
        
        int titanAttValue = CityService.instance.getUserEffectValue(userInfo, TechEffectType.TitanAllAttack);
        for (TechEffectType type : TechEffectType.titanAttTypes) {
            GameUtility.add(effects, type.id(), titanAttValue);
        }
        int titanDefValue = CityService.instance.getUserEffectValue(userInfo, TechEffectType.TitanAllDefend);
        for (TechEffectType type : TechEffectType.titanDefTypes) {
            GameUtility.add(effects, type.id(), titanDefValue);
        }
        int titanHpValue = CityService.instance.getUserEffectValue(userInfo, TechEffectType.TitanAllHp);
        for (TechEffectType type : TechEffectType.titanHpTypes) {
            GameUtility.add(effects, type.id(), titanHpValue);
        }
        
        
        int reduceAttValue = CityService.instance.getUserEffectValue(userInfo, TechEffectType.battleAttReduce);
        for (TechEffectType type : TechEffectType.reduceAttTypes) {
            GameUtility.add(effects, type.id(), reduceAttValue);
        }
        
        reduceAttValue = CityService.instance.getUserEffectValue(userInfo, TechEffectType.battleAttReduceTroop);
        for (TechEffectType type : TechEffectType.reduceAttTypes) {
            GameUtility.add(effects, type.id(), reduceAttValue);
        }
        
        if (inAlliBattle) {
//            TechEffectType[] abTypes = new TechEffectType[] { TechEffectType.alliBattleBuff };
//            for (TechEffectType type : abTypes) {
//                addBattleTechEffectValue(userInfo, effects, type);
//            }
            int addValue = CityService.instance.getUserEffectValue(userInfo, TechEffectType.alliBattleBuff);
            for (TechEffectType type : TechEffectType.attTypes) {
                GameUtility.add(effects, type.id(), addValue);
            }
            for (TechEffectType type : TechEffectType.defTypes) {
                GameUtility.add(effects, type.id(), addValue);
            }
            for (TechEffectType type : TechEffectType.hpTypes) {
                GameUtility.add(effects, type.id(), addValue);
            }
        }
        
        if (crossTech) {
            for (TechEffectType type : TechEffectType.crossBattleEffectTypes) {
                Integer value = CityService.instance.getUserEffectValue(userInfo, type);
                if (value != null && value.intValue() != 0) {
                    if (type == TechEffectType.crossBattleBuff) {
                        for (TechEffectType t : TechEffectType.attTypes) {
                            GameUtility.add(effects, t.id(), value);
                        }
                        for (TechEffectType t : TechEffectType.defTypes) {
                            GameUtility.add(effects, t.id(), value);
                        }
                        for (TechEffectType t : TechEffectType.hpTypes) {
                            GameUtility.add(effects, t.id(), value);
                        }
                    } else {
                        TechEffectType realBattleType = TechEffectType.crossBattleEffectMap.get(type);
                        GameUtility.addAnyValue(effects, realBattleType.id(), value);
                    }
                }
            }
        }
        
        List<Integer> ret = new ArrayList<Integer>();
        for (Entry<Integer, Integer> entry : effects.entrySet()) {
            ret.add(entry.getKey());
            ret.add(entry.getValue());
        }
        return ret;
    }
    
    

    public List<Integer> getPVPOnlyEffects(long userId) {
        List<Integer> result = Lists.newArrayList();
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user != null) {
            for (TechEffectType type : TechEffectType.pvpBattleEffectTypes) {
                int attValue = CityService.instance.getUserEffectValue(user, type);
                if (attValue != 0) {
                    result.add(type.id());
                    result.add(attValue);
                }
            }
        }
        return result;
    }

    public List<Integer> getAttackWorldBossEffects(long userId) {
        UserInfo userInfo = AccountService.instance.getUserInfo(userId);
        List<Integer> list = this.getBattleEffects(userId, false);

        Map<Integer, Integer> effects = GameUtility.convertIntListToMap(list);
        int attValue = CityService.instance.getUserEffectValue(userInfo, TechEffectType.attackWorldBoss);
        if (attValue != 0) {
            for (TechEffectType type : TechEffectType.attTypes) {
                GameUtility.add(effects, type.id(), attValue);
            }
        }
        return GameUtility.convertMapToIntList(effects);
    }

    public boolean serverInCrossWar() {
        return SpaceWarService.instance.isWarInFightTime() || SuperCarnivalService.instance.isWarInFightTime();
    }

    public List<Integer> getAttackOtherCityBattleEffects(long userId) {
        UserInfo userInfo = AccountService.instance.getUserInfo(userId);
        List<Integer> list = this.getBattleEffects(userId, false, userInfo.isJumpedToServer(ConstantConfig.server_id) || serverInCrossWar());

        Map<Integer, Integer> effects = GameUtility.convertIntListToMap(list);
        int hpValue = CityService.instance.getUserEffectValue(userInfo, TechEffectType.battleAttackerHp);
        if (hpValue != 0) {
            for (TechEffectType type : TechEffectType.hpTypes) {
                GameUtility.add(effects, type.id(), hpValue);
            }
        }
        
        int attValue = CityService.instance.getUserEffectValue(userInfo, TechEffectType.battleAttackerAtt);
        if (attValue != 0) {
            for (TechEffectType type : TechEffectType.attTypes) {
                GameUtility.add(effects, type.id(), attValue);
            }
        }

        int defValue = CityService.instance.getUserEffectValue(userInfo, TechEffectType.battleAttackerDef);
        if (defValue != 0) {
            for (TechEffectType type : TechEffectType.defTypes) {
                GameUtility.add(effects, type.id(), defValue);
            }
        }
        
        return GameUtility.convertMapToIntList(effects);
    }

    public List<Integer> getDefenceSelfCityBattleEffects(long userId) {
        UserInfo userInfo = AccountService.instance.getUserInfo(userId);
        List<Integer> list = this.getBattleEffects(userId, false, userInfo.isJumpedToServer(ConstantConfig.server_id) || serverInCrossWar());

        Map<Integer, Integer> effects = GameUtility.convertIntListToMap(list);
        int hpValue = CityService.instance.getUserEffectValue(userInfo, TechEffectType.battleDefenderHp);
        if (hpValue != 0) {
            for (TechEffectType type : TechEffectType.hpTypes) {
                GameUtility.add(effects, type.id(), hpValue);
            }
        }

        int attValue = CityService.instance.getUserEffectValue(userInfo, TechEffectType.battleDefenderAtt);
        if (attValue != 0) {
            for (TechEffectType type : TechEffectType.attTypes) {
                GameUtility.add(effects, type.id(), attValue);
            }
        }

        for (TechEffectType effectType : new TechEffectType[] { TechEffectType.battleTowerSpellCD, TechEffectType.battleTowerSpellAttack,
                TechEffectType.battleCityDefence ,TechEffectType.tqtb,TechEffectType.weak,TechEffectType.defenceWeak}) {
            int value = CityService.instance.getUserEffectValue(userInfo, effectType);
            if (value != 0) {
                GameUtility.add(effects, effectType.id(), value);
            }
        }
        
        return GameUtility.convertMapToIntList(effects);
    }
    
    public List<Integer> getBattleEffects4CrossBattle(long userId) {
    	UserInfo userInfo = AccountService.instance.getUserInfo(userId);
        List<Integer> list = this.getBattleEffects(userId, false, true);

        Map<Integer, Integer> effects = GameUtility.convertIntListToMap(list);
        addBattleTechEffectValue(userInfo, effects, TechEffectType.battleAttackerHp);
        addBattleTechEffectValue(userInfo, effects, TechEffectType.battleAttackerAtt);
        addBattleTechEffectValue(userInfo, effects, TechEffectType.battleAttackerDef);
        
        addBattleTechEffectValue(userInfo, effects, TechEffectType.battleDefenderHp);
        addBattleTechEffectValue(userInfo, effects, TechEffectType.battleDefenderAtt);
        addBattleTechEffectValue(userInfo, effects, TechEffectType.battleCityDefence);
        
        for (TechEffectType effectType : new TechEffectType[] { TechEffectType.battleTowerSpellCD, TechEffectType.battleTowerSpellAttack,
                TechEffectType.battleCityDefence ,TechEffectType.tqtb,TechEffectType.weak,TechEffectType.defenceWeak}) {
        	addBattleTechEffectValue(userInfo, effects, effectType);
        }
        
        List<Integer> effectList = GameUtility.convertMapToIntList(effects);
        List<Integer> pvpBattleTechs = BattleService.instance.getPVPOnlyEffects(userId);
        effectList.addAll(pvpBattleTechs);
        return effectList;
    }

    public BattleResult finishAllianceNpcBattle(Battle battle) {
        BattleResult battleResult = BattleResultService.instance.processBattle(battle);
        List<MarchingTroop> attackTroops = BattleResultService.instance.processAllianceNpcResult(battle, battleResult);
        MapNode mapNode = MapNodeManager.getInstance().getMapNodeWrite(battle.getNodeId());

        List<TroopInfo> defenceTroops = new ArrayList<TroopInfo>();

        for (TroopInfo troopInfo : battleResult.troops) {
            if (battleResult.defenders.contains(troopInfo.getUserId())) {
                defenceTroops.add(troopInfo);
            }
        }

        long npcId = -1;
        if (attackTroops.size() > 0) {
            npcId = attackTroops.get(0).getNpcId();
        }

        if (!battleResult.isAttackerWin) {
            // 必须先清空marchingTroop中的怪物队列,否则 reinforce队列enterNode会触发死循环
            for (MarchingTroop troop : attackTroops) {
                TroopInfo troopInfo = TroopService.instance.getTroopInfo(troop.getUserId(), troop.getId());
                TroopService.instance.withdraw(troopInfo);
            }
            // 删除bossNpc内存对象
            WorldAllianceBossNpc bossInfo = WorldAllianceBossNpcManager.getInstance().getAllianceBossNcp(npcId, false);
            if (bossInfo != null) {
                WorldAllianceBossNpcManager.getInstance().deleteBossNpc(bossInfo);
            }

            // 旗帜变成正常状态
            AllianceMapNode allianceMapNode = ((AllianceMapNode) mapNode);
            AllianceBuildingInfo building = AllianceBuildingService.instance.getAllianceBuilding(allianceMapNode.getAllianceId(), allianceMapNode.getBuildingId());
            AllianceBuildingService.instance.clearAllianceBossBurning(building);
        } else {
            // 怪物要住在了节点,要更新troop的起止节点,不记录多个军队
            MarchingTroop attackTroop = attackTroops.get(0);
            TroopInfo npcTroop = TroopService.instance.getTroopInfo(attackTroop.getUserId(), attackTroop.getId());
            TroopService.instance.enterNode(npcTroop, mapNode);

            // 同步npc最新数据
            AllianceBossNpcInfo npcInfo = AllianceBossService.instance.getAllianceBossNpc(npcId);
            if (npcInfo != null) {
                WorldAllianceBossNpcManager.getInstance().syncInfo(npcInfo);
            }
        }

        for (TroopInfo troopInfo : defenceTroops) {
            if (troopInfo.getSoldiers().isEmpty()) {
                TroopService.instance.safeRemove(troopInfo);
            } else if (battleResult.retreatUserIds.contains(troopInfo.getUserId())) {
                TroopService.instance.withdraw(troopInfo);
            } else {
                boolean isDefenceWin = (!battleResult.isAttackerWin);
                try {
                    if (isDefenceWin) {
                        TroopService.instance.enterNode(troopInfo, mapNode);
                    } else {
                        TroopService.instance.withdraw(troopInfo);
                    }
                } catch (Exception e) {
                    if (e instanceof RPCError) {
                        LoggerService.debug(String.format("troop %d user %d enter node %d failed after battle %d", troopInfo.getId(), troopInfo.getUserId(),
                                mapNode.getId(), battle.getId()), e);
                    } else {
                        LoggerService.error(String.format("troop %d user %d enter node %d failed after battle %d", troopInfo.getId(), troopInfo.getUserId(),
                                mapNode.getId(), battle.getId()), e);
                    }
                    LoggerService.debug("troop {} user {} enter node {} failed after battle {}", troopInfo.getId(), troopInfo.getUserId(), mapNode.getId(), battle.getId());
                    TroopService.instance.withdraw(troopInfo);
                }
            }
        }

        if (battle.isQuickFight()) {
            BattleResultService.instance.sendQuickFightResult(battle.getFirstAttackerTroopId(), mapNode, battleResult.isAttackerWin);
        }

        mapNode.update();
        BattleService.instance.startWaitingAttack(mapNode);
        return battleResult;
    }

    // private void syncAllianceBossTroop(MarchingTroop troopInfo, long
    // allianceId) {
    // if (troopInfo != null) {
    // LoggerService.debug("syncAllianceBossTroop allianceId:"+allianceId);
    // List<AllianceMember> members =
    // AllianceService.instance.getAllianceMembers(allianceId);
    // for (AllianceMember mem : members) {
    // WorldMessageManager.instance.send(mem.getUserId(),
    // ViewService.instance.createUpdateTroopMessage(troopInfo));
    // }
    // }
    // }

    private boolean addTroops(List<TroopInfo> allTroops, Set<Long> filter, List<TroopInfo> filterTroops) {
        boolean result = true;
        for (TroopInfo t : allTroops) {
            if (filter.contains(t.getUserId())) {
                if (t.isRallyLeader()) {
                    if (filterTroops.size() == 0) {
                        filterTroops.add(t);
                    } else {
                        result = false;
                        filterTroops.add(0, t);
                    }
                } else {
                    filterTroops.add(t);
                }
            }
        }
        return result;
    }

    private void checkAndSendProtectReparation(BattleResult battleResult) {
    	if(battleResult.isAttackerWin && battleResult.mapNode.isCity()){
    		long mapNodeUserId = battleResult.mapNode.getUserId();
        	for(long userId:battleResult.defenders){
        		if(userId != mapNodeUserId){ 
        			continue;
        		}
        		UserInfo user = AccountService.instance.getUserInfo(userId);
        		if(user.getAllianceId() <= 0){
        			continue;
        		}
        		Map<Integer, Integer> deaths = new HashMap<Integer, Integer>();
        		Map<Integer, Integer> woundeds = new HashMap<Integer, Integer>();
        		deaths.putAll(battleResult.deathSoliderMap.get(userId));
        		woundeds.putAll(battleResult.woundedSoliderMap.get(userId));
        		if(!battleResult.attackers.isEmpty()){
        			long attackerId = battleResult.attackers.iterator().next();
                    UserProtectService.instance.protectReparation(user, deaths, woundeds, attackerId);
        		}
        	}
        }
    }
    
    public BattleResult finishBattle(Battle battle) {
        BattleResult battleResult = BattleResultService.instance.processBattle(battle);
        BattleResultService.instance.processPvpResult(battleResult);
        MapNode mapNode = MapNodeManager.getInstance().getMapNodeWrite(battle.getNodeId());
        
        // 防守方先处理，确定中立节点所属关系
        List<TroopInfo> troops = new ArrayList<TroopInfo>();
        List<TroopInfo> defenderTroops = new ArrayList<TroopInfo>();
        List<TroopInfo> attackerTroops = new ArrayList<TroopInfo>();
        boolean rallyOrderValid = addTroops(battleResult.troops, battleResult.defenders, defenderTroops);
        rallyOrderValid &= addTroops(battleResult.troops, battleResult.attackers, attackerTroops);
        if (!rallyOrderValid) {
            try {
                LoggerService.debug("find rally order error!battleId={}, battleData={}", battle.getId(), battle.getFinalBattleData().toString());
            } catch (Exception e) {
                LoggerService.error("rally to string error!", e);
            }
        }
        troops.addAll(defenderTroops);
        troops.addAll(attackerTroops);
        for (TroopInfo troopInfo : troops) {
            if (troopInfo.getSoldiers().isEmpty() || checkTroopsEmptySoldier(troopInfo.getSoldiers())) {
                TroopService.instance.safeRemove(troopInfo);
            } else if (battleResult.retreatUserIds.contains(troopInfo.getUserId())) {
                TroopService.instance.withdraw(troopInfo);
            } else {
                UserInfo troopUserInfo = AccountService.instance.getUserInfo(troopInfo.getUserId());
                boolean isEnemyNode = BattleService.instance.isEnemy(troopUserInfo, mapNode);
                boolean isDefender = battleResult.defenders.contains(troopUserInfo.getId());
                boolean win = (isDefender && !battleResult.isAttackerWin) || (!isDefender && battleResult.isAttackerWin);
                try {
                    if (mapNode.isResourceNode() || mapNode.isKingdomNode() || mapNode.isKingdomTower() || mapNode.isTreasureNode() || mapNode.isViceCityNode()) {
                        if (!win) {
                            TroopService.instance.withdraw(troopInfo);
                        } else {
                            TroopService.instance.enterNode(troopInfo, mapNode);
                        }
                    } else if(mapNode.isSuperCarnivalCity()) {
                    	if (!win) {
                            TroopService.instance.withdraw(troopInfo);
                        }else {
                        	boolean canEnter = SuperCarnivalRobService.instance.canEnterCarnivalCity(troopInfo.getCrossCarnivalId(), troopInfo.getUserId(), (AllianceCarnivalCityNode)mapNode);
                        	if(canEnter) {
                        		TroopService.instance.enterNode(troopInfo, mapNode);
                        	}else {
                        		TroopService.instance.withdraw(troopInfo);
                        	}
                        }
                    }else {
                        if (isEnemyNode) {
                            TroopService.instance.withdraw(troopInfo);
                        } else {
                            TroopService.instance.enterNode(troopInfo, mapNode);
                        }
                    }
                } catch (Exception e) {
                    if (e instanceof RPCError) {
                        LoggerService.debug(String.format("troop %d user %d enter node %d failed after battle %d", troopInfo.getId(), troopInfo.getUserId(),
                                mapNode.getId(), battle.getId()), e);
                    } else {
                        LoggerService.error(String.format("troop %d user %d enter node %d failed after battle %d", troopInfo.getId(), troopInfo.getUserId(),
                                mapNode.getId(), battle.getId()), e);
                    }
                    LoggerService.debug("troop {} user {} enter node {} failed after battle {}", troopInfo.getId(), troopInfo.getUserId(), mapNode.getId(), battle.getId());
                    TroopService.instance.withdraw(troopInfo);
                }
            }
        }
        if (battle.isQuickFight()) {
            BattleResultService.instance.sendQuickFightResult(battle.getFirstAttackerTroopId(), mapNode, battleResult.isAttackerWin);
        }
        // if (battleResult.isAttackerWin && mapNode.isAllianceCity()) {
        //     AllianceCityNode allianceCity = (AllianceCityNode) mapNode;
        //     if (KingdomWarService.instance.isCrownAlliance(allianceCity.getAllianceId()) && KingdomWarService.instance.isInCrownGuard()) {
        //         long attackerUserId = battleResult.attackers.iterator().next();
        //         UserInfo attackerUser = AccountService.instance.getUserInfo(attackerUserId);
        //         WorldAlliance attackAlliance = WorldAllianceManager.getInstance().getAllianceRead(allianceCity.getAllianceId());
        //         if (attackerUser.hasAlliance()) {
        //             AllianceBuildingInfo attackerAllianceCity = AllianceBuildingService.instance.getAllianceBuilding(attackerUser.getAllianceId(), GlobalType.mapAllianceCity);
        //             if(attackerAllianceCity == null) {
        //             	LoggerService.debug("changeCrownAlliance attackerAllianceCity is null allianceId:{}",attackerUser.getAllianceId());
        //             }
        //             if(attackerAllianceCity != null && attackerAllianceCity.isDemolished()) {
        //             	LoggerService.debug("changeCrownAlliance attackerAllianceCity isDemolished allianceId:{}",attackerUser.getAllianceId());
        //             }
        //             if(BanService.instance.isBanUserId(attackAlliance.getChiefId())) {
        //             	LoggerService.debug("changeCrownAlliance attackAlliance chief is ban allianceId:{},chief:{}",attackerUser.getAllianceId(),attackAlliance.getChiefId());
        //             }
        //             if (attackerAllianceCity != null && !attackerAllianceCity.isDemolished() && !BanService.instance.isBanUserId(attackAlliance.getChiefId())) {
        //                 KingdomWarService.instance.changeCrownAlliance(attackerUser.getAllianceId(), allianceCity.getAllianceId());
        //             }
        //         }
        //     }
        // }
        checkAndSendProtectReparation(battleResult);
        if(mapNode.getGid() == GlobalType.mapAllianceCarnivalCity.id()) {
        	BattleService.instance.startWaitingAttackCarnival(mapNode);
        }else {
        	BattleService.instance.startWaitingAttack(mapNode, battle.getId());
        }
        
        processChangeTitanStamina(battle.getFinalBattleData().getAttackUserTitanHpLeft());
        return battleResult;
    }

    /**
     * 处理
     * @param titanHpLeftRate
     */
    private void processChangeTitanStamina(Map<Long, Map<Integer, Double>> titanHpLeftRate) {
    	for(Long userId : titanHpLeftRate.keySet()) {
    		Map<Integer, Double> titanHpRateMap = titanHpLeftRate.get(userId);
    		if(titanHpRateMap != null) {
    			for(Entry<Integer, Double> entry : titanHpRateMap.entrySet()) {
    				int type = entry.getKey();
    				double rate = entry.getValue();
    				int costStamina = (int)(GlobalConf.instance.getTitanMarchingStaminaMin() * (1-rate));
    				costStamina = Math.max(costStamina, GlobalConf.instance.getTitanStaminaRatio());
    				Titan titan = TitanService.instance.getTitan(userId, type);
    				LoggerService.debug("processChangeTitanStamina userId :{},type :{},rate :{} costStamina :{}",userId,type,rate,costStamina);
    				titan.setStamina(Math.max(0, titan.getStamina() - costStamina));
    				TitanService.instance.updateTitan(titan);
    			}
    		}
    	}
	}

	public BattleResult finishActivityBattle(Battle battle) {
        BattleResult battleResult = BattleResultService.instance.processBattle(battle);
        // 同步数据
        CrossOptimizeManager.sendGetBattleResultMessage(battle.getWatcherIds(), battle.getId(), battleResult.isAttackerWin);

        ActivityNPCNode npcNode = (ActivityNPCNode) battleResult.mapNode;
        NpcConf conf = NpcConfManager.getInstance().getNpcConfig(npcNode.getGid(), npcNode.getLevel());
        NpcBattleResult npcBattleResult = BattleResultService.instance.processActivityNpcResult(battle, battleResult, conf);
        Set<Long> attackers = battleResult.attackers;
        long firstAttackerId = attackers.iterator().next();
        UserInfo firstAttacker = AccountService.instance.getUserInfo(firstAttackerId);
        if (battle.isQuickFight()) {
            BattleResultService.instance.sendQuickFightResult(battle.getFirstAttackerTroopId(), npcNode, battleResult.isAttackerWin);
        }

        WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(npcBattleResult.conf.getSoldierGid());
        long bossLeftHp = npcBattleResult.getBossLeftHp();
        long totalHp = warriorConf.getHp();
        for (TroopInfo troopInfo : battleResult.troops) {
            // 活动野怪要消耗体力
            troopInfo.setUsedStamina(0);
            TroopService.instance.update(troopInfo);

            // 累计积分
            long userId = troopInfo.getUserId();
            long damageScore = 0;
            long damagePersent = 0;
            double damageRatio = 0;
            if (npcBattleResult.damageScoreMap.containsKey(userId)) {
                damageScore = npcBattleResult.damageScoreMap.get(userId);
                damageRatio = npcBattleResult.userDamageMap.get(userId);
                // 精确到小数点3位
                damagePersent = (int) Math.round(damageRatio * 1000);
            }

            List<Reward> scoreRewards = ActivityMonsterManager.instance.getScoreRewards(damageRatio, npcNode.getLevel());

            Mails.sendActivityBossScoreMail(userId, damageScore, warriorConf.getHp(), damagePersent, conf.getSoldierGid(), npcNode.getLevel(), battleResult, scoreRewards, bossLeftHp, totalHp);
            ActivityManager.addActivityRewardLog(userId, ActivityManager.act_kill_monster_score_reward_name, scoreRewards, String.valueOf(npcNode.getGid()), String.valueOf(npcNode.getLevel()), String
                    .valueOf(damageScore));
            if (battleResult.retreatUserIds.contains(troopInfo.getUserId())) {
                TroopService.instance.withdraw(troopInfo);
            } else {
                if (troopInfo.getSoldiers().isEmpty()) {
                    TroopService.instance.safeRemove(troopInfo);
                } else {
                    TroopService.instance.withdraw(troopInfo);
                }
            }
            ActivityService.instance.addUserActivityMonsterDayCount(userId);
        }

        if (battleResult.isAttackerWin) {

            if (firstAttacker.hasAlliance()) {
                // 击杀怪物
                List<AllianceMember> members = AllianceService.instance.getAllianceMembers(firstAttacker.getAllianceId());
                for (AllianceMember mem : members) {
                    if (!WorldUserManager.getInstance().isActiveUser(mem.getUserId())) {
                        continue;
                    }
                    List<Reward> killedRewards = ActivityMonsterManager.instance.getKilledRandomReward(npcNode.getGid(), npcNode.getLevel());
                    Mails.sendActivityBossKillMailByUser(killedRewards, mem.getUserId(), true, conf.getSoldierGid());
                    ActivityManager.addActivityRewardLog(mem.getUserId(), ActivityManager.act_kill_monster_alli_killed_reward_name, killedRewards, String.valueOf(npcNode.getGid()), String
                            .valueOf(npcNode.getLevel()), String.valueOf(mem.getAllianceId()));
                }
            } else {
                // 个人奖励
                List<Reward> randomRewards = ActivityMonsterManager.instance.getKilledRandomReward(npcNode.getGid(), npcNode.getLevel());
                Mails.sendActivityBossKillMailByUser(randomRewards, firstAttacker.getId(), false, conf.getSoldierGid());
                ActivityManager.addActivityRewardLog(firstAttacker.getId(), ActivityManager.act_kill_monster_killed_reward_name, randomRewards, String.valueOf(npcNode.getGid()), String
                        .valueOf(npcNode.getLevel()));
            }
            // 删除活动boss节点
            NpcService.instance.deleteActivityNpcNode(npcNode);
        } else {
            double leftHp = npcBattleResult.bossLeftHpRate;
            //            if (npcBattleResult.bossLeftHpMap != null && !npcBattleResult.bossLeftHpMap.isEmpty()) {
            //                leftHp = npcBattleResult.bossLeftHpMap.values().iterator().next();
            //            }
            NpcService.instance.updateActivityNpcHp(npcNode, leftHp);
            BattleService.instance.startWaitingAttack(npcNode);
        }
        return battleResult;
    }

    public BattleResult finishWaterMonsterBattle(Battle battle) {
        BattleResult battleResult = BattleResultService.instance.processBattle(battle);

        // 同步数据
        CrossOptimizeManager.sendGetBattleResultMessage(battle.getWatcherIds(), battle.getId(), battleResult.isAttackerWin);

        Set<Long> attackers = battleResult.attackers;
        long firstAttackerId = attackers.iterator().next();
        UserInfo firstAttacker = AccountService.instance.getUserInfo(firstAttackerId);
        WaterMonsterNode npcNode = (WaterMonsterNode) battleResult.mapNode;
        NpcConf conf = NpcConfManager.getInstance().getNpcConfig(npcNode.getGid(), npcNode.getLevel());
        NpcBattleResult npcBattleResult = BattleResultService.instance.processActivityNpcResult(battle, battleResult, conf);
        if (battle.isQuickFight()) {
            BattleResultService.instance.sendQuickFightResult(battle.getFirstAttackerTroopId(), npcNode, battleResult.isAttackerWin);
        }

        WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(npcBattleResult.conf.getSoldierGid());
        long bossLeftHp = npcBattleResult.getBossLeftHp();
        long totalHp = warriorConf.getHp();
        for (TroopInfo troopInfo : battleResult.troops) {
            troopInfo.setUsedStamina(0);
            TroopService.instance.update(troopInfo);

            long userId = troopInfo.getUserId();
            long damageScore = 0;
            long damagePersent = 0;
            if (npcBattleResult.damageScoreMap.containsKey(userId)) {
                damageScore = npcBattleResult.damageScoreMap.get(userId);
                damagePersent = (long) Math.round(npcBattleResult.userDamageMap.get(userId) * 1000);
            }
            List<Reward> scoreRewards = WaterMonsterActivityManager.instance.getDamageReward(npcNode.getActivityId(), npcNode.getLevel(), damageScore);
            Mails.sendActivityBossScoreMail(userId, damageScore, warriorConf.getHp(), damagePersent, conf.getSoldierGid(), npcNode.getLevel(), battleResult, scoreRewards, bossLeftHp, totalHp);
            ActivityManager.addActivityRewardLog(userId, ActivityManager.water_monster_score_reward_name, scoreRewards, String.valueOf(npcNode.getGid()), String.valueOf(npcNode.getLevel()), String
                    .valueOf(damageScore));
            if (troopInfo.getSoldiers().isEmpty()) {
                TroopService.instance.safeRemove(troopInfo);
            } else {
                TroopService.instance.withdraw(troopInfo);
            }
            ActivityService.instance.addUserWaterMonsterDayCount(userId, npcNode.getActivityId());
        }

        if (battleResult.isAttackerWin) {
            if (firstAttacker.hasAlliance()) {
                List<AllianceMember> members = AllianceService.instance.getAllianceMembers(firstAttacker.getAllianceId());
                for (AllianceMember mem : members) {
                    List<Reward> killRewards = WaterMonsterActivityManager.instance.getKillReward(npcNode.getActivityId(), npcNode.getLevel());
                    Mails.sendActivityBossKillMailByUser(killRewards, mem.getUserId(), true, conf.getSoldierGid());
                    ActivityManager.addActivityRewardLog(mem.getUserId(), ActivityManager.water_monster_alli_kill_reward_name, killRewards, String.valueOf(npcNode.getGid()), String.valueOf(npcNode
                            .getLevel()), String.valueOf(mem.getAllianceId()));
                }
            } else {
                // 个人奖励
                List<Reward> randomRewards = WaterMonsterActivityManager.instance.getKillReward(npcNode.getActivityId(), npcNode.getLevel());
                Mails.sendActivityBossKillMailByUser(randomRewards, firstAttacker.getId(), false, conf.getSoldierGid());
                ActivityManager.addActivityRewardLog(firstAttacker.getId(), ActivityManager.water_monster_kill_reward_name, randomRewards, String.valueOf(npcNode.getGid()), String.valueOf(npcNode
                        .getLevel()));
            }
            NpcService.instance.deleteWaterMonster(npcNode);
        } else {
            double leftHp = npcBattleResult.bossLeftHpRate;
            //            if (npcBattleResult.bossLeftHpMap != null && !npcBattleResult.bossLeftHpMap.isEmpty()) {
            //                leftHp = npcBattleResult.bossLeftHpMap.values().iterator().next();
            //            }
            NpcService.instance.updateWaterMonster(npcNode, leftHp, npcNode.getActivityId());
            BattleService.instance.startWaitingAttack(npcNode);
        }
        return battleResult;
    }

    @Deprecated //业务调整, 走Rally了
    public BattleResult finishSummonMonsterBattle(Battle battle) {
        BattleResult battleResult = BattleResultService.instance.processBattle(battle);

        // 同步数据
        CrossOptimizeManager.sendGetBattleResultMessage(battle.getWatcherIds(), battle.getId(), battleResult.isAttackerWin);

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
            troopInfo.setUsedStamina(0);
            TroopService.instance.update(troopInfo);

            long userId = troopInfo.getUserId();
            long damageScore = 0;
            long damagePersent = 0;
            if (npcBattleResult.damageScoreMap.containsKey(userId)) {
                damageScore = npcBattleResult.damageScoreMap.get(userId);
                damagePersent = (int) Math.round(npcBattleResult.userDamageMap.get(userId) * 1000);
            }

            List<Reward> scoreRewards = SummonMonsterRewardConf.getDamageReward(npcNode.getGid(), npcNode.getLevel(), damagePersent);
            if (scoreRewards.isEmpty()) {
                scoreRewards = SummonMonsterRewardConf.getMinReward(userId);
            }
            Mails.sendActivityBossScoreMail(userId, damageScore, warriorConf.getHp(), damagePersent, conf.getSoldierGid(), npcNode.getLevel(), battleResult, scoreRewards, bossLeftHp, totalHp);
            ActivityManager.addActivityRewardLog(userId, ActivityManager.summon_monster_score_reward_name, scoreRewards, String.valueOf(npcNode.getGid()), String.valueOf(npcNode.getLevel()), String
                    .valueOf(damageScore));
            if (troopInfo.getSoldiers().isEmpty()) {
                TroopService.instance.safeRemove(troopInfo);
            } else {
                TroopService.instance.withdraw(troopInfo);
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
                // 个人奖励
                List<Reward> randomRewards = SummonMonsterRewardConf.getKillReward(npcNode.getGid(), npcNode.getLevel());
                if (randomRewards.isEmpty()) {
                    randomRewards = SummonMonsterRewardConf.getMinReward(firstAttacker.getId());
                }
                Mails.sendActivityBossKillMailByUser(randomRewards, firstAttacker.getId(), false, conf.getSoldierGid());
                ActivityManager.addActivityRewardLog(firstAttacker.getId(), ActivityManager.summon_monster_kill_reward_name, randomRewards, String.valueOf(npcNode.getGid()), String.valueOf(npcNode
                        .getLevel()));
            }
            AllianceSummonService.instance.deleteSummonNode(npcNode);
        } else {
            double leftHp = npcBattleResult.bossLeftHpRate;
            //            if (npcBattleResult.bossLeftHpMap != null && !npcBattleResult.bossLeftHpMap.isEmpty()) {
            //                leftHp = npcBattleResult.bossLeftHpMap.values().iterator().next();
            //            }
            AllianceSummonService.instance.updateSummonNode(npcNode, leftHp);
            BattleService.instance.startWaitingAttack(npcNode);
        }
        return battleResult;
    }

    // boss现在正在节点上,并且当前的boss战是有效的
    public boolean hasValidBossAttacking(MapNode mapNode) {
        boolean ret = false;
        if (AllianceBossService.instance.nodeAllianceBossCanFight(mapNode)) {
            AllianceMapNode allianceNode = (AllianceMapNode) mapNode;
            long bossTroopId = allianceNode.getAllianceBossTroopId();
            if (bossTroopId > 0) {
                MarchingTroop bossTroop = MarchingTroopManager.getInstance().getTroopRead(bossTroopId);
                return bossTroop != null && bossTroop.isAllianceBossStay();
            } else {
                return false;
            }
        } else {
            ret = false;
        }
        return ret;

    }

    public void checkBattleIsFailed(MapNode mapNode) {
        if (mapNode.isInBattle()) {
            Battle battle = WorldBattleManager.getInstance().getBattleRead(mapNode.getBattleId());
            if (battle == null || Time.nowLong() - battle.getFinishTime() > 60000 + battle.getCurrentJoinedTroopDataList().size() * 3000) {
                LoggerService.error("found failed battle , id {}, node {}", new Object[] { mapNode.getBattleId(), mapNode.getUserId() });
                failBattle(mapNode.getId());
            }
        }
    }

    public void failBattle(long nodeId) {
        MapNode mapNode = MapNodeManager.getInstance().getMapNodeWrite(nodeId);
        Battle battle = WorldBattleManager.getInstance().getBattleWrite(mapNode.getBattleId());
        if (battle != null) {
            battle.delete();
        }
        mapNode.setInBattle(false);
        mapNode.update();
        Map<Long, Long> troops = new HashMap<Long, Long>(mapNode.getMarchingTroops());
        for (long troopId : troops.keySet()) {
            TroopInfo troopInfo = TroopService.instance.getTroopInfo(troops.get(troopId), troopId);
            if (troopInfo != null) {
                try {
                    if (troopInfo.getStatus() == TroopStatus.battle) {
                        troopInfo.setStatus(TroopStatus.stay);
                    }
                    TroopService.instance.withdraw(troopInfo);
                } catch (Exception e2) {
                    TroopService.instance.safeRemove(troopInfo);
                    LoggerService.error("withdraw failed after battle finished failed, troop id " + troopInfo.getId() + ", user " + troopInfo.getUserId(), e2);
                }
            } else {
                MapNodeTroopManager.removeMarchingTroop(nodeId, troopId);
            }
        }
        troops = new HashMap<Long, Long>(mapNode.getDefendTroops());
        for (long troopId : troops.keySet()) {
            TroopInfo troopInfo = TroopService.instance.getTroopInfo(troops.get(troopId), troopId);
            if (troopInfo != null) {
                try {
                    TroopService.instance.enterNode(troopInfo, mapNode);
                } catch (Exception e2) {
                    TroopService.instance.safeRemove(troopInfo);
                    LoggerService.error("enter node failed after battle finished failed, troop id " + troopInfo.getId() + ", user " + troopInfo.getUserId(), e2);
                }
            } else {
                MapNodeTroopManager.removeDefendingTroop(nodeId, troopId);
            }
        }
    }

    public List<Integer> getTitanBattleInfoFromBattleResult(BattleResult result, long userId) {
        if (result.battle != null && result.battle.getFinalBattleData() != null) {
            BattleData data = result.battle.getFinalBattleData();
            for (BattleTroopData t : data.marchingTroops) {
                if (t.userView != null && t.userView.id == userId) {
                    return Lists.newArrayList(t.userView.titanBattleInfo);
                }
            }
            for (BattleTroopData t : data.enteringTroops) {
                if (t.userView != null && t.userView.id == userId) {
                    return Lists.newArrayList(t.userView.titanBattleInfo);
                }
            }
            for (BattleTroopData t : data.joinedTroopDataList) {
                if (t.userView != null && t.userView.id == userId) {
                    return Lists.newArrayList(t.userView.titanBattleInfo);
                }
            }
        }
        return new ArrayList<>();
    }

    public List<Integer> getTitanSkinInfoFromBattleResult(BattleResult result, long userId) {
        if (result.battle != null && result.battle.getFinalBattleData() != null) {
            BattleData data = result.battle.getFinalBattleData();
            for (BattleTroopData t : data.marchingTroops) {
                if (t.userView != null && t.userView.id == userId) {
                    return Lists.newArrayList(t.userView.titanSkinInfo);
                }
            }
            for (BattleTroopData t : data.enteringTroops) {
                if (t.userView != null && t.userView.id == userId) {
                    return Lists.newArrayList(t.userView.titanSkinInfo);
                }
            }
            for (BattleTroopData t : data.joinedTroopDataList) {
                if (t.userView != null && t.userView.id == userId) {
                    return Lists.newArrayList(t.userView.titanSkinInfo);
                }
            }
        }
        return new ArrayList<>();
    }

    public List<Integer> getFighterBattleInfoFromBattleResult(BattleResult result, long userId) {
        if (result.battle != null && result.battle.getFinalBattleData() != null) {
            BattleData data = result.battle.getFinalBattleData();
            for (BattleTroopData t : data.marchingTroops) {
                if (t.userView != null && t.userView.id == userId) {
                    return Lists.newArrayList(t.userView.fighterBattleInfo);
                }
            }
            for (BattleTroopData t : data.enteringTroops) {
                if (t.userView != null && t.userView.id == userId) {
                    return Lists.newArrayList(t.userView.fighterBattleInfo);
                }
            }
            for (BattleTroopData t : data.joinedTroopDataList) {
                if (t.userView != null && t.userView.id == userId) {
                    return Lists.newArrayList(t.userView.fighterBattleInfo);
                }
            }
        }
        return new ArrayList<>();
    }

    public List<Integer> getBattleTechsFromBattleResult(BattleResult result, long userId) {
        if (result.battle != null && result.battle.getFinalBattleData() != null) {
            BattleData data = result.battle.getFinalBattleData();

            for (BattleTroopData t : data.marchingTroops) {
                if (t.userView != null && t.userView.id == userId) {
                    return Lists.newArrayList(t.userView.battleTechs);
                }
            }
            for (BattleTroopData t : data.enteringTroops) {
                if (t.userView != null && t.userView.id == userId) {
                    return Lists.newArrayList(t.userView.battleTechs);
                }
            }
            for (BattleTroopData t : data.joinedTroopDataList) {
                if (t.userView != null && t.userView.id == userId) {
                    return Lists.newArrayList(t.userView.battleTechs);
                }
            }
        }
        return new ArrayList<Integer>();
    }

    public BattleResult finishPveChapterBattle(Battle battle) {
        BattleResult battleResult = BattleResultService.instance.processBattle(battle);

        // 同步数据
        CrossOptimizeManager.sendGetBattleResultMessage(battle.getWatcherIds(), battle.getId(), battleResult.isAttackerWin);

        PveChapterNode npcNode = (PveChapterNode) battleResult.mapNode;

        int chapterGid = battle.getPveGid();
        PveLevelConf conf = PveConfManager.getLevelConf(chapterGid);

        TroopInfo troopInfo = battleResult.troops.get(0);
        BattleResultService.instance.sendQuickFightResult(battle.getFirstAttackerTroopId(), npcNode, battleResult.isAttackerWin);
        TroopService.instance.update(troopInfo);
        TroopService.instance.withdraw(troopInfo);

        List<Reward> rewards = Lists.newArrayList();
        if (battleResult.isAttackerWin) {
            PveChapterNodeInfo info = UserPveChapterService.instance.findPveNode(npcNode.getInfoId());
            if (info != null) {
                info.setLastAttackTime(Time.nowInt());
                UserPveChapterService.instance.updatePveNode(info);
            }

            UserPveChapter chapter = UserPveChapterService.instance.findPveChapter(troopInfo.getUserId(), chapterGid);
            if (!chapter.isReward()) {
                rewards.addAll(conf.getRewrads());
                chapter.setRewardTime(Time.nowInt());
                UserPveChapterService.instance.updatePveChapter(chapter);
            }
            addPveChapterLog(chapter.getUserId(), rewards, chapter.getGid());
//            UserStageTaskService.instance.recordStageTask(chapter.getUserId(), StageTaskType.AttackPveChapter, 1);
        }
        Mails.sendAttackNpc6Mail(npcNode, battleResult, rewards, chapterGid);
        BattleService.instance.startWaitingAttack(npcNode);
        return battleResult;
    }

    private void addPveChapterLog(long userId, List<Reward> rewards, int chapterGid) {
        try {
            if (rewards.size() > 0) {
                for (Reward reward : rewards) {
                    RewardLog log = new RewardLog(reward.getId(), reward.getLevel(), reward.getCount(), String.valueOf(chapterGid));
                    log.setLogName("pvechp1");
                    RequestContext.addRewardLog(userId, log);
                }
            } else {
                RewardLog log = new RewardLog(0, 0, 0, String.valueOf(chapterGid));
                log.setLogName("pvechp2");
                RequestContext.addRewardLog(userId, log);
            }
        } catch (Exception e) {
            LoggerService.error("add add pve chapter log log error");
        }
    }
    

    /**
     * 支持设定lua state数量的初始化操作，一般是给命令行程序使用
     */
    public void onBootstrap(int luaStateCount) {
        long time = Time.nowLong();
        engineWrapper.initLuaStates(luaStateCount);
        LoggerService.info("init lua states completed, used " + (Time.nowLong() - time) + " ms.");
        time = Time.nowLong();
        JavaBattleEngineWrapper.init(ConfigManager.getInstance().getConf());
        LoggerService.info("init java battle engine completed, used " + (Time.nowLong() - time) + " ms.");
    }

    /**
     * 默认游戏服务器的 战斗引擎启动，使用默认的lua state初始化数量
     */
    public void onBootstrap() {
        long time = Time.nowLong();
        engineWrapper.initLuaStates();
        LoggerService.info("init lua states completed, used " + (Time.nowLong() - time) + " ms.");
        time = Time.nowLong();
        JavaBattleEngineWrapper.init(ConfigManager.getInstance().getConf());
        LoggerService.info("init java battle engine completed, used " + (Time.nowLong() - time) + " ms.");
    }

    public BattleEngineWrapper getEngineWrapper() {
        return engineWrapper;
    }

    public double computeTitanPveRatio(long userId) {
        int cityLevel = CityService.instance.getCityLevel(userId) + 1;
        return Math.pow(cityLevel * GlobalConf.instance.getTitanPve1(), GlobalConf.instance.getTitanPve2());
    }

    public double computeFighterPveRatio(long userId) {
        int cityLevel = CityService.instance.getCityLevel(userId) + 1;
        return Math.pow(cityLevel * GlobalConf.instance.getFighterPve1(), GlobalConf.instance.getFighterPve2());
    }
    
    public boolean checkTroopsOnlyContainsTitanOrFighter(Map<Integer, Integer> soliders) {
    	boolean result = true;
    	for(Integer gid : soliders.keySet()) {
    		if(!GlobalType.isTitan(gid) && !GlobalType.isFighter(gid)) {
    			result = false;
    			break;
    		}
    	}
    	return result;
    }

    public boolean checkTroopsEmptySoldier(Map<Integer, Integer> soldiers) {
        boolean result = true;
        for (int gid : soldiers.keySet()) {
            if (!GlobalType.isFighter(gid) && !GlobalType.isTitan(gid)) {
                result = false;
                break;
            }
        }
        return result;
    }
}
