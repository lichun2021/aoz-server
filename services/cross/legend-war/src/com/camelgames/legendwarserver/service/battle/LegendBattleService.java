package com.camelgames.legendwarserver.service.battle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import org.apache.commons.lang.StringUtils;

import com.alibaba.fastjson.JSON;
import com.camelgames.doomsdayserver.BattleSeedGenerator;
import com.camelgames.doomsdayserver.GameEnums.BattleFieldPosition;
import com.camelgames.doomsdayserver.GameEnums.BattleType;
import com.camelgames.doomsdayserver.GameEnums.CityBattleRole;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.LegendWarKillConfManager;
import com.camelgames.doomsdayserver.configs.NpcConf;
import com.camelgames.doomsdayserver.configs.NpcConfManager;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.legendwar.bean.LegendAlliInfo;
import com.camelgames.doomsdayserver.legendwar.bean.LegendUserInfo;
import com.camelgames.doomsdayserver.lua.server.JavaBattleEngineWrapper;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleArmyData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleRetreatUser;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopWarriorData;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCBattleFight;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRetreatBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCWatchBattle;
import com.camelgames.doomsdayserver.rpc.impl.TestHandler;
import com.camelgames.doomsdayserver.service.battle.BattleEngineWrapper;
import com.camelgames.doomsdayserver.service.battle.NpcBattleResult;
import com.camelgames.doomsdayserver.service.battle.TroopFormation;
import com.camelgames.legendwarserver.GameStorageManager;
import com.camelgames.legendwarserver.bean.LegendWarTroop;
import com.camelgames.legendwarserver.rpc.LegendCommonResponse;
import com.camelgames.legendwarserver.rpc.RequestContext;
import com.camelgames.legendwarserver.schedule.LegendBattleFightEvent;
import com.camelgames.legendwarserver.schedule.LegendFinishBattleEvent;
import com.camelgames.legendwarserver.schedule.LegendScheduleEventManager;
import com.camelgames.legendwarserver.service.LegendMailService;
import com.camelgames.legendwarserver.service.LegendNpcService;
import com.camelgames.legendwarserver.service.LegendOptimizeManager;
import com.camelgames.legendwarserver.service.LegendRallyService;
import com.camelgames.legendwarserver.service.LegendService;
import com.camelgames.legendwarserver.service.LegendSystemConfigService;
import com.camelgames.legendwarserver.service.LegendTroopService;
import com.camelgames.legendwarserver.service.LegendViewService;
import com.camelgames.legendwarserver.service.LoggerService;
import com.camelgames.legendwarserver.world.LegendActNode;
import com.camelgames.legendwarserver.world.LegendBattle;
import com.camelgames.legendwarserver.world.LegendMapNode;
import com.camelgames.legendwarserver.world.LegendMapNodeManager;
import com.camelgames.legendwarserver.world.LegendMapNodeTroopManager;
import com.camelgames.legendwarserver.world.LegendMarchingTroop;
import com.camelgames.legendwarserver.world.LegendMarchingTroopManager;
import com.camelgames.legendwarserver.world.WorldLegendBattleManager;
import com.camelgames.legendwarserver.world.WorldLegendMessageManager;
import com.camelgames.legendwarserver.world.WorldLegendUser;
import com.camelgames.legendwarserver.world.WorldLegendUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class LegendBattleService {
    public static LegendBattleService instance;
    int formationUnitCol = 5;
    int formationUnitRow = 5;
    float formationUnitXGap = 0.5f;
    float formationUnitYGap = 0.5f;
    int battleFieldWidth = 60;
    int battleFieldHeight = 80;
    GameStorageManager storageManager;

    BattleEngineWrapper engineWrapper = new BattleEngineWrapper();

    public void onBootstrap() {
        long time = Time.nowLong();
        engineWrapper.initLuaStates();
        LoggerService.info("init lua states completed, used " + (Time.nowLong() - time) + " ms.");

        JavaBattleEngineWrapper.init(ConfigManager.getInstance().getConf());
    }

    public LegendBattleService() {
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

    public void joinBattle(LegendWarTroop troopInfo, LegendMapNode mapNode) {
        List<LegendWarTroop> troops = new ArrayList<LegendWarTroop>();
        troops.add(troopInfo);
        if (troopInfo.isRallyLeader()) {
            troops.addAll(LegendRallyService.instance.getPartnerTroops(troopInfo));
        }

        joinBattle(troops, mapNode, null);
    }

    public void joinBattle(List<LegendWarTroop> troopInfos, LegendMapNode mapNode, List<Long> watingAttackRemovedTroopIds) {
        LegendBattle battle = WorldLegendBattleManager.getInstance(mapNode.getWarId()).getBattleWrite(mapNode.getBattleId());
        boolean needFight = false;
        for (LegendWarTroop troopInfo : troopInfos) {
            if (battle.getCurrentJoinedTroopIds().contains(troopInfo.getId())) {
                LoggerService.debug("ignore joined troop in joinBattle {} user {} node {}", troopInfo.getId(), troopInfo.getUserId(), mapNode.getId());
                continue;
            }
            needFight = true;
            if (battle.getCurrentJoinedTroopIds().isEmpty() && troopInfo.getEndMarchTime() > battle.getStartTime()) { // 修正到达时间有误差导致快速战斗无法获取进攻方部队的问题
                LoggerService.info("troop {} end march time < battle start time", troopInfo.getId());
                troopInfo.setEndMarchTime(battle.getStartTime());
                LegendTroopService.instance.update(troopInfo);
            }
            LegendMapNodeTroopManager.removeWaitingAttackTroop(mapNode.getId(), mapNode.getWarId(), troopInfo.getId(),watingAttackRemovedTroopIds);
            if (LegendBattleService.instance.isEnemy(troopInfo, mapNode)) {
                if (battle.getFirstAttackerId() == UserInfo.NO_USER) {
                    battle.setFirstAttackerId(troopInfo.getUserId());
                    battle.setFirstAttackerTroopId(troopInfo.getId());
                    
                    long lastPathNode = troopInfo.getFromNodeId();
                    battle.setFirstAttackerPosX(LegendMapNode.idToX(lastPathNode));
                    battle.setFirstAttackerPosY(LegendMapNode.idToY(lastPathNode));
                    if (troopInfo.isRallyTroop()) {
                        battle.setType(BattleType.rally);
                    } else {
                        if (mapNode.isLegendMonster()) {
                            battle.setType(BattleType.legendMonster);
                        } else if (mapNode.isNpc5()) {
                            battle.setType(BattleType.WaterMonster);
                        }
                    }

                } else if (isEnemy(troopInfo.getUserId(), battle.getFirstAttackerId())) {
                    throw RPCExceptions.unknow();
                }
            }
        }
        if (needFight) {
            battle.update();
            fight(battle, watingAttackRemovedTroopIds);
        }
    }

    public void waitBattle(LegendWarTroop troopInfo) {
        waitBattle(Lists.newArrayList(troopInfo));
    }

    public void waitBattle(List<LegendWarTroop> troopInfos) {
        for (LegendWarTroop troopInfo : troopInfos) {
            LegendTroopService.instance.setTroopStatus(troopInfo, TroopStatus.waitingAttack);
            LegendTroopService.instance.addWaitingAttackTroopInNode(troopInfo);
        }
    }

    public RPCWatchBattle.Response watchBattle(long watcherUserId, LegendMapNode cityNode) {
        LegendBattle battle = WorldLegendBattleManager.getInstance(cityNode.getWarId()).getBattleRead(cityNode.getBattleId());
        if (battle == null) {
            cityNode = LegendMapNodeManager.getInstance(cityNode.getWarId()).getMapNodeWrite(cityNode.getId());
            cityNode.setInBattle(false);
            cityNode.update();
            return null;
        } else {
            WorldLegendBattleManager.getInstance(cityNode.getWarId()).addWatcher(cityNode.getBattleId(), watcherUserId);
            WorldLegendUser user = WorldLegendUserManager.getInstance().getUserWrite(watcherUserId);
            user.addWatchBattleId(battle.getId());
            user.update();

            RPCWatchBattle.Response ret = WorldLegendBattleManager.getInstance(cityNode.getWarId()).getWatchBattleCache(battle.getId());
            if (ret == null || Time.nowInt() - ret.createTime > 2) {
                ret = new RPCWatchBattle.Response();
                ret.battleData = battle.getCurrentBattleData().copy();
//                ret.battleData.joinedTroopDataList = null;
                if (!LegendSystemConfigService.instance.isWatchBattleOptimize()) {
                    //这个是历史代码，理论上watchBattle可以直接用 battle.getCurrentBattleData()中缓存的marchingTroops数据，不需要到数据库从新去获取
                    ret.battleData.marchingTroops = getArmyDataList(cityNode, null);
                }
                ret.battleData.retreatUsers = new ArrayList<BattleRetreatUser>();
                for (BattleRetreatUser retreatedUser : battle.getRetreatUsers()) {
                    if (!ret.battleData.retreatedUserSoldiers.containsKey(retreatedUser.userId)) {
                        ret.battleData.retreatUsers.add(retreatedUser);
                    }
                }
                
                ret.battleData.attackerLastPathX = battle.getFirstAttackerPosX();
                ret.battleData.attackerLastPathY = battle.getFirstAttackerPosY();

                ret.battleData.users = this.getBattleUserList(battle.getCurrentJoinedTroopDataList(), battle, cityNode);
                ret.battleData.skipFrame = (int) (((Time.nowLong() - battle.getStartTime()) / ConstantConfig.battle_frame_time) - battle.getCurrentBattleData().snapData.frameCount);

                List<BattleTroopData> allTroopData = new ArrayList<BattleTroopData>();
                allTroopData.addAll(ret.battleData.joinedTroopDataList);
                allTroopData.addAll(ret.battleData.marchingTroops);

                ret.battleData.attacker = battle.getFirstAttackerId();
                ret.battleData.defender = battle.getFirstDefenderId();
                
                ret.battleData.setArmySourceId();

                ret.x = LegendMapNode.idToX(cityNode.getId());
                ret.y = LegendMapNode.idToY(cityNode.getId());
                ret.createTime = Time.nowInt();
                
                ret.battleData.marchingTroops = allTroopData;
                
                LegendViewService.instance.fillResponseMessage(ret);
                WorldLegendBattleManager.getInstance(cityNode.getWarId()).setWatchBattleCache(battle.getId(), ret);
                LoggerService.debug("set watchbattle cache {} {}", battle.getId(), watcherUserId);
            } else {
                LoggerService.debug("reuse watchbattle cache {} {}", battle.getId(), watcherUserId);
            }

            WorldLegendMessageManager.instance.sendToUser(watcherUserId, ret);
            return ret;
        }
    }

    public LegendBattle startBattle(LegendMapNode mapNode) {
        mapNode = LegendMapNodeManager.getInstance(mapNode.getWarId()).getMapNodeWrite(mapNode.getId());
        long startTime = Time.nowLong();
        LegendBattle battle = mapNode.createBattle();
        battle.setStartTime(startTime);
        battle.setInitRandomSeed((int) (startTime % (30 * 24 * 3600) + battle.hashCode()));
        battle.setBattleSeed(BattleSeedGenerator.createRandomSeed());
        battle.setCurrentBattleData(this.createInitBattleData(mapNode, battle));
        battle.setFirstDefenderId(mapNode.getUserId());
        battle.create();
        mapNode.setInBattle(true);
        mapNode.update();

        if (mapNode.isCity()) {
            LegendTroopService.instance.createCityDefenceTroop(mapNode);
        }
        for (LegendWarTroop troopInfo : LegendTroopService.instance.getDefendTroopList(mapNode.getId(), mapNode.getWarId())) {
            LegendTroopService.instance.setTroopStatus(troopInfo, TroopStatus.battle);
        }
        LoggerService.debug("battle {} started", battle.getId());
        return battle;
    }

    public Map<Long, ViewUserSimple> getBattleUserList(List<BattleTroopData> armies, LegendBattle battle, LegendMapNode node) {
        Map<Long, ViewUserSimple> ret = new HashMap<Long, ViewUserSimple>();
        for (BattleTroopData army : armies) {
            long userId = army.userId;
            ViewUserSimple view = null;
            if (LegendSystemConfigService.instance.isWatchBattleOptimize() && army.userView != null) {
                //这个函数只在watchBattle的时候调用，并不需要实时去刷新相关的玩家数据，在army中包含的是服务器上一次fight的缓存，理论上应该够用了
                view = army.userView;
            } else {
                LegendWarTroop troopInfo = LegendTroopService.instance.getTroopInfo(army.troopId);
                if (troopInfo == null) {
                    LoggerService.debug("getBattleUserList troopinfo is null userId:{} ,troopId:{}", userId, army.troopId);
                    continue;
                }

                if (userId == UserInfo.NPC_USER) {
                    if (battle.isLegendMonster() || battle.isWaterMonster()) {
                        view = army.userView;
                    } else {
                        view = LegendViewService.instance.createNpcView(userId);
                        view.x = LegendMapNode.idToX(troopInfo.getFromNodeId());
                        view.y = LegendMapNode.idToY(troopInfo.getFromNodeId());
                        view.armySourceId = army.armySourceId;
                        view.name = army.userView.name;
                    }
                } else {
                    CityBattleRole role = getCityBattleRole(node, troopInfo.getUserId());
                    view = LegendViewService.instance.createBattleUserView(userId, role, troopInfo.getFighterId());
                }
            }
            ret.put(army.userId, view);
        }
        return ret;
    }

    private List<BattleTroopData> getArmyDataList(LegendMapNode mapNode, List<Long> watingAttackRemovedTroopIds) {
        LegendBattle battle = WorldLegendBattleManager.getInstance(mapNode.getWarId()).getBattleRead(mapNode.getBattleId());

        List<BattleTroopData> ret = new ArrayList<BattleTroopData>();
        List<LegendWarTroop> troopInfos = new ArrayList<LegendWarTroop>();
        for (LegendWarTroop troopInfo : LegendTroopService.instance.getDefendTroopList(mapNode.getId(), mapNode.getWarId())) {
            if (!battle.getCurrentJoinedTroopIds().contains(troopInfo.getId())) {
                troopInfos.add(troopInfo);
            }
        }
        GameUtility.randomSort(troopInfos);
        LoggerService.debug("get army list, node {}, marching troop {}", new Object[] { mapNode.getId(), JsonUtils.toString(mapNode.getMarchingTroops()) });
        
        
        List<LegendWarTroop> marchingTroopsA = Lists.newArrayList(); // 已经从watingAttack中移出的marchingTroopsA
        List<LegendWarTroop> marchingTroopsB = Lists.newArrayList(); // 未从watingAttack中移出的marchingTroopsB
        for (long troopId : mapNode.getMarchingTroops().keySet()) {
            LegendWarTroop troopInfo = LegendTroopService.instance.getTroopInfo(troopId);
            if (troopInfo != null) {
            	if (troopInfo.canJoinPVPBattle()) {
                    if (watingAttackRemovedTroopIds != null && watingAttackRemovedTroopIds.contains(troopInfo.getId())) {
                        marchingTroopsA.add(troopInfo);
                    } else {
                        marchingTroopsB.add(troopInfo);
                    }
                }
            } else {
                LoggerService.debug("troop {} not found in getArmyDataList ", troopId);
            }
        }
        Collections.sort(marchingTroopsA, new Comparator<LegendWarTroop>() {
            @Override
            public int compare(LegendWarTroop o1, LegendWarTroop o2) {
                return Long.compare(o1.getEndMarchTime(), o2.getEndMarchTime());
            }
        });
        Collections.sort(marchingTroopsB, new Comparator<LegendWarTroop>() {
            @Override
            public int compare(LegendWarTroop o1, LegendWarTroop o2) {
                return Long.compare(o1.getEndMarchTime(), o2.getEndMarchTime());
            }
        });
        List<LegendWarTroop> marchingTroops = new ArrayList<LegendWarTroop>();
        marchingTroops.addAll(marchingTroopsA);
        marchingTroops.addAll(marchingTroopsB);
        
        for (LegendWarTroop troopInfo : marchingTroops) {
            if (troopInfo.getId() != battle.getFirstAttackerTroopId()) {
                continue;
            }
            if (!battle.getCurrentJoinedTroopIds().contains(troopInfo.getId())) {
                troopInfos.add(troopInfo);
                if (troopInfo.isRallyLeader()) {
                    troopInfos.addAll(LegendRallyService.instance.getPartnerTroops(troopInfo));
                }
            }
        }

        for (LegendWarTroop troopInfo : marchingTroops) {
            if (troopInfo.getId() == battle.getFirstAttackerTroopId()) {
                continue;
            }
            boolean canJoin = false;

            if (!battle.getCurrentJoinedTroopIds().contains(troopInfo.getId())) {
                if (troopInfo.getUserId() == mapNode.getUserId() && mapNode.isCity()) {
                    canJoin = true;
                } else {
                    boolean joined = false;
                    for (LegendWarTroop joinedTroop : troopInfos) {
                        if (joinedTroop.getUserId() == troopInfo.getUserId()) {
                            joined = true;
                        }
                    }
                    for (BattleTroopData joinedTroop : battle.getCurrentJoinedTroopDataList()) {
                        if (joinedTroop.userId == troopInfo.getUserId()) {
                            joined = true;
                        }
                    }
                    if (!isEnemy(troopInfo, mapNode)) {
                        canJoin = !joined;
                    }
                    if (!isEnemy(troopInfo.getUserId(), battle.getFirstAttackerId())) {
                        canJoin = !joined && !battle.isRallyBattle() && !troopInfo.isRallyTroop();
                    }
                }
            }
            if (canJoin) {
                troopInfos.add(troopInfo);
                if (troopInfo.isRallyLeader()) {
                    troopInfos.addAll(LegendRallyService.instance.getPartnerTroops(troopInfo));
                }
            }
        }

        for (LegendWarTroop troopInfo : troopInfos) {
            if (!mapNode.getWaitingAttackTroops().containsKey(troopInfo.getId())) {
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

        if (mapNode.isLegendMonster()) {
            if (!battle.getCurrentJoinedTroopIds().contains(LegendWarTroop.NPC_TROOP_ID)) {
                ret.addAll(LegendNpcService.instance.getActivityMonsterTroopDataByNode(mapNode));
            }
        }
        return ret;
    }

    public BattleTroopData buildBattleTroopDataInSpeedUp(LegendBattle battle, LegendWarTroop troopInfo) {
        int arrivedFrame = (int) Math.max(0, ((troopInfo.getEndMarchTime() - battle.getStartTime()) / ConstantConfig.battle_frame_time));
        BattleTroopData troopData = new BattleTroopData();
        troopData.arriveFrame = arrivedFrame;
        troopData.troopId = troopInfo.getId();
        troopData.speedupData = true;
        troopData.userId = troopInfo.getUserId();

        return troopData;
    }

    public BattleTroopData buildBattleTroopData(LegendBattle battle, LegendMapNode mapNode, LegendWarTroop troopInfo) {
        int armyId = getArmyId(battle.getCurrentBattleData(), troopInfo);
        long arrivedTime = troopInfo.getEndMarchTime();
        int arrivedFrame = (int) Math.max(0, ((troopInfo.getEndMarchTime() - battle.getStartTime()) / ConstantConfig.battle_frame_time));
        TroopFormation formation = new TroopFormation(troopInfo.getUserId(), troopInfo.getSoldiers(), troopInfo.isRallyTroop());
        WorldLegendUser user = WorldLegendUserManager.getInstance().getUserRead(troopInfo.getUserId());
        long armySourceId = user.getBattleArmySourceId();
        BattleTroopData troopData = new BattleTroopData();
        troopData.troopId = troopInfo.getId();
        troopData.userId = troopInfo.getUserId();
        CityBattleRole role = getCityBattleRole(mapNode, troopInfo.getUserId());
        troopData.userView = LegendViewService.instance.createBattleUserView(troopInfo.getUserId(),role,troopInfo.getFighterId());
        troopData.armyId = armyId;
        troopData.armySourceId = armySourceId;
        troopData.arriveTime = arrivedTime;
        troopData.arriveFrame = arrivedFrame;
        troopData.isAttack = isEnemy(troopInfo, mapNode);
        BattleFieldPosition pos = isEnemy(troopInfo, mapNode) ? BattleFieldPosition.bottom : BattleFieldPosition.top;
        formation.buildData(troopData, pos);
        return troopData;
    }

    public void fight(LegendBattle battle, List<Long> watingAttackRemovedTroopIds) {
        battle = WorldLegendBattleManager.getInstance(battle.getWarId()).getBattleWrite(battle.getId());
        LegendMapNode mapNode = LegendMapNodeManager.getInstance(battle.getWarId()).getMapNodeWrite(battle.getNodeId());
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
        BattleData battleData = LegendBattleService.instance.createInitBattleData(mapNode, battle);
        battleData.marchingTroops = troopDataList;
        battleData.retreatUsers = battle.getRetreatUsers();
        
        battleData.attacker = battle.getFirstAttackerId();
        battleData.defender = battle.getFirstDefenderId();
        if (battleData.defender > 0 && GlobalConf.instance.getPvpDamageRate() != 0) {
            battleData.pvpDamageRate = GlobalConf.instance.getPvpDamageRate();
        }
        
        battleData.attackerLastPathX = battle.getFirstAttackerPosX();
        battleData.attackerLastPathY = battle.getFirstAttackerPosY();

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
        
        battleData.setArmySourceId();
        
        int fightTime = (int) (Time.nowLong() - battle.getStartTime());
        RPCBattleFight.Response response = fight(battleData, fightTime);
        battle.setTotalTime((int) (response.totalTime));
        battle.setCurrentBattleData(response.battleData);
        battle.setFinalBattleData(response.finalBattleData);
        battle.update();
        for (LegendWarTroop joinedTroop : getBattleJoinedTroopList(battle.getCurrentBattleData())) {
            if (joinedTroop.getStatus() != TroopStatus.battle) {
                LegendTroopService.instance.setTroopStatus(joinedTroop, TroopStatus.battle);
            }
            joinedTroop.setEndBattleTime(battle.getFinishTime());
            LegendTroopService.instance.update(joinedTroop);
        }
        // bug 集结部队到达目标节点后开始战斗,参与集结的部队显示倒计时为00:00
        for (LegendWarTroop joinedTroop : getBattleJoinedTroopList(battle.getCurrentBattleData())) {
            if (joinedTroop.isRallyLeader()) {
                for (LegendWarTroop partnerTroop : LegendRallyService.instance.getPartnerTroops(joinedTroop)) {
                    LegendCommonResponse.addUpdateView(partnerTroop.getUserId(), LegendViewService.instance.createRallyTroopView(joinedTroop));
                }
            }
        }
        LegendFinishBattleEvent event = null;
        if (quickFight) {
            event = new LegendFinishBattleEvent(battle, 0);
        } else {
            event = new LegendFinishBattleEvent(battle);
        }
        LegendScheduleEventManager.instance.submit(event);

    }

    public List<LegendWarTroop> getBattleJoinedTroopList(BattleData battleData) {
        List<LegendWarTroop> ret = new ArrayList<LegendWarTroop>();
        for (BattleTroopData troopData : battleData.joinedTroopDataList) {
            if (troopData.troopId == LegendWarTroop.NPC_TROOP_ID) {
                continue;
            }
            LegendWarTroop joinedTroop = LegendTroopService.instance.getTroopInfo(troopData.troopId);
            if (joinedTroop == null) {
                LoggerService.debug("fight error troopId:{} is null, battleId:{}", troopData.troopId, battleData.id);
            } else {
                ret.add(joinedTroop);
            }
        }
        return ret;
    }

    private boolean checkQuickFight(LegendBattle battle, List<BattleTroopData> troopDataList) {
        long mapNodeId = battle.getNodeId();
        LegendMapNode mapNode = LegendMapNodeManager.getInstance(battle.getWarId()).getMapNodeRead(mapNodeId);
        long attackerPower = 0;
        long defencerPower = 0;
        for (BattleTroopData troopData : troopDataList) {
            if ((troopData.userId == UserInfo.NPC_USER && battle.isLegendMonster()) || (troopData.userId == UserInfo.NPC_USER && battle.isWaterMonster())) {
                Map<Integer, Double> npcWarriorMap = new HashMap<Integer, Double>();
                for (BattleTroopWarriorData d : troopData.warriors) {
                    npcWarriorMap.putAll(d.soldiers);
                }
                defencerPower += WarriorConfManager.getInstance().getWarriorPowerDouble(npcWarriorMap);
            } else {
                LegendWarTroop troopInfo = LegendTroopService.instance.getTroopInfo(troopData.troopId);
                if (troopData.arriveTime <= battle.getStartTime()) {
                    long power = WarriorConfManager.getInstance().getWarriorPower(troopInfo.getSoldiers());

                    if (this.isEnemy(troopInfo, mapNode)) {
                        attackerPower += power;
                    } else {
                        defencerPower += power;
                    }
                }
            }
        }
        return attackerPower > defencerPower * ConstantConfig.quick_fight_power_rate || defencerPower > attackerPower * ConstantConfig.quick_fight_power_rate;
    }

    private int getArmyId(BattleData initBattleData, LegendWarTroop troopInfo) {
        LegendUserInfo user = LegendService.instance.findLegendUser(troopInfo.getUserId());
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
            request.battleData = battleData;
            request.fightTime = fightTime;
            GameUtility.saveMessageBase(request, "battle_request/battle" + battleData.id + "." + Time.nowLong() + ".request");
            long time = Time.nowLong();
            boolean javaBattleEngine = LegendSystemConfigService.instance.isOpenJavaBattleEngine();
            RPCBattleFight.Response response = javaBattleEngine
                    ? JavaBattleEngineWrapper.processFightRequest(request) : engineWrapper.processFightRequest(request);
            LoggerService.debug("fight request duration: " + (Time.nowLong() - time));

            if (LegendSystemConfigService.instance.enableDebugBattleEngineTest()) {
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
                            com.camelgames.doomsdayserver.service.LoggerService.debug("find battle {} score not same but msgpack string score is match!", battleData.id);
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
            RuntimeException exception = new RuntimeException(e);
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

    public BattleData createInitBattleData(LegendMapNode mapNode, LegendBattle battle) {
        BattleData data = new BattleData();
        data.snapData.timeNotCounted = 0;
        data.snapData.itemId = 0;
        data.snapData.frameCount = 0;
        data.snapData.startTime = battle.getStartTime();
        data.snapData.randomSeed = battle.getBattleSeed();
        data.id = battle.getId();
        data.maxWarriorInBattle = ConstantConfig.max_warrior_in_battle;
        data.disableTech = mapNode.isNpc1();
        return data;
    }

    public BattleReport getBattleReport(long id) {
        long realId = id / 10000;
        int serverId = (int) (id % 10000);
        JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
        return dbTool.get(BattleReport.class, realId);
    }

    public void removeMarchingArmyToBattle(LegendMapNode node, LegendMarchingTroop marchingTroop) {
        LegendWarTroop troopInfo = LegendTroopService.instance.getTroopInfo(marchingTroop.getId());
        if (troopInfo.getStatus() == TroopStatus.battle) {
            throw RPCExceptions.unknow();
        }

        LegendBattle battle = WorldLegendBattleManager.getInstance(node.getWarId()).getBattleRead(node.getBattleId());
        if (battle.getWatcherIds().size() > 0) {
            LegendBattleService.instance.deleteMarchingArmyToBattleWatcher(node, marchingTroop.getId());
        }

        if (battle.willJoin(marchingTroop.getId())) {
            LegendScheduleEventManager.instance.submit(new LegendBattleFightEvent(battle.getId(), 0));
        }
        WorldLegendBattleManager.getInstance(node.getWarId()).setWatchBattleCache(battle.getId(), null);
    }

    public void addMarchingArmyToBattleWatcher(LegendMapNode toNode, long troopId, boolean fullData) {
        LegendBattle battle = WorldLegendBattleManager.getInstance(toNode.getWarId()).getBattleRead(toNode.getBattleId());
        LegendMarchingTroop troop = LegendMarchingTroopManager.getInstance(toNode.getWarId()).getTroopRead(troopId);
        if (battle.getWatcherIds().size() > 0 && battle.getFinishTime() > troop.getEndMarchTime()) {
            LegendWarTroop troopInfo = LegendTroopService.instance.getTroopInfo(troop.getId());
            BattleTroopData armyData = null;
            if (fullData) {
                armyData = this.buildBattleTroopData(battle, toNode, troopInfo);
            } else {
                armyData = this.buildBattleTroopDataInSpeedUp(battle, troopInfo);
            }
            LegendOptimizeManager.sendAddMarchingTroopMessage(battle, armyData, toNode);
        }
        WorldLegendBattleManager.getInstance(toNode.getWarId()).setWatchBattleCache(battle.getId(), null);
    }

    public void deleteMarchingArmyToBattleWatcher(LegendMapNode toNode, long troopId) {
        LegendBattle battle = WorldLegendBattleManager.getInstance(toNode.getWarId()).getBattleRead(toNode.getBattleId());
        LegendMarchingTroop troop = LegendMarchingTroopManager.getInstance(toNode.getWarId()).getTroopRead(troopId);
        if (battle.getWatcherIds().size() > 0 && battle.getFinishTime() > troop.getEndMarchTime()) {
            LegendOptimizeManager.sendDeleteMarchingTroop(battle.getWatcherIds(), troop.getId(), battle.getId());
        }
        WorldLegendBattleManager.getInstance(toNode.getWarId()).setWatchBattleCache(battle.getId(), null);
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

        WorldLegendUser user1 = WorldLegendUserManager.getInstance().getUserRead(user1Id);
        WorldLegendUser user2 = WorldLegendUserManager.getInstance().getUserRead(user2Id);
        return !user1.hasAlliance() || !user2.hasAlliance() || user1.getAllianceId() != user2.getAllianceId();
    }

    public boolean isEnemy(LegendUserInfo user, LegendMapNode node) {
        return isEnemy(user.getId(), node);
    }

    public boolean isEnemy(long userId, LegendMapNode node) {
        if (userId == UserInfo.NPC_USER) {
            if (node.isNpc() || node.isLegendMonster() || node.isNpc5()) {
                return false;
            } else {
                return true;
            }
        }
        if (userId == UserInfo.NO_USER) {
            return false;
        }
        WorldLegendUser user = WorldLegendUserManager.getInstance().getUserRead(userId);
        if (user == null) {
            return false;
        }
        return isEnemy(userId, node.getUserId());
    }

    public boolean isEnemy(LegendWarTroop troopInfo, LegendMapNode mapNode) {
        long userId = troopInfo.getUserId();
        if (userId == UserInfo.NPC_USER) {
            return isEnemy(userId, mapNode);
        } else {
            return isEnemy(troopInfo.getUserId(), mapNode);
        }
    }

    public boolean isEnemy(LegendWarTroop troopInfo1, LegendWarTroop troopInfo2) {
        return isEnemy(troopInfo1.getUserId(), troopInfo2.getUserId());
    }

    public boolean isEnemy(LegendUserInfo userInfo, LegendAlliInfo allianceInfo) {
        return !userInfo.hasAlliance() || allianceInfo == null || userInfo.getAllianceId() != allianceInfo.getId();
    }

    public RPCRetreatBattle.Response startRetreatBattle(LegendBattle battle, LegendMapNode mapNode, long userId) {
        battle = WorldLegendBattleManager.getInstance(battle.getWarId()).getBattleWrite(battle.getId());
        for (BattleRetreatUser quitingUser : battle.getRetreatUsers()) {
            if (quitingUser.userId == userId) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }
        }
        WorldLegendUser user = WorldLegendUserManager.getInstance().getUserRead(userId);
        BattleRetreatUser retreatUser = new BattleRetreatUser();
        retreatUser.time = Time.nowLong() + ConstantConfig.battle_retreat_time * Time.Second;
        retreatUser.frame = (int) ((retreatUser.time - battle.getStartTime()) / ConstantConfig.battle_frame_time);
        retreatUser.userId = userId;
        retreatUser.armySourceId = user.getBattleArmySourceId();
        battle.addRetreatUser(retreatUser);
        battle.update();
        LegendScheduleEventManager.instance.submit(new LegendBattleFightEvent(battle.getId(), retreatUser.time));
        List<Long> watchers = new ArrayList<Long>(battle.getWatcherIds());
        watchers.remove(userId);
        LegendOptimizeManager.sendRetreatBattleMessage(watchers, retreatUser, mapNode);
        RPCRetreatBattle.Response response = LegendViewService.instance.createRetreatBattleMessage(retreatUser, mapNode);
        return response;
    }

    public void unwatchBattle(long userId, long battleId) {
        WorldLegendUser user = WorldLegendUserManager.getInstance().getUserWrite(userId);
        WorldLegendBattleManager.getInstance(LegendMapNode.getWarIdByBattleId(battleId)).removeWatcher(battleId, userId);
        user.removeWatchBattleId(battleId);
        user.update();
    }

    public void unwatchAllBattle(long userId) {
        WorldLegendUser user = WorldLegendUserManager.getInstance().getUserWrite(userId);
        List<Long> battleIds = Lists.newArrayList(user.getWatchBattleIds());
        for (long battleId : battleIds) {
            unwatchBattle(userId, battleId);
        }
    }

    public boolean hasAttacking(LegendMapNode node) {
        if (!node.getRallyingTroops().isEmpty()) {
            return true;
        }
        boolean isEmptyNpc9Node = node.getDefendTroops().isEmpty() && node.isNpc9();
        if (isEmptyNpc9Node && !node.getMarchingTroops().isEmpty()) {
            return true;
        }
        for (long troopId : node.getMarchingTroops().keySet()) {
            Long userId = node.getMarchingTroops().get(troopId);
            if (isEnemy(userId, node)) {
                return true;
            }
        }
        return false;
    }

    private boolean hasUserTroop(List<LegendWarTroop> troops, long userId) {
        for (LegendWarTroop troop : troops) {
            if (troop.getUserId() == userId) {
                return true;
            }
        }
        return false;
    }
    
    public void startWaitingAttack(LegendMapNode mapNode) {
        startWaitingAttack(mapNode, null);
    }

    public void startWaitingAttack(LegendMapNode mapNode, Long battleId) {
    	 if (battleId != null) {
             LoggerService.debug("battleId {} loopIdx waitingAttackTroops {}", battleId, JSON.toJSONString(mapNode.getWaitingAttackTroops()));
         }
         List<Long> watingAttackRemovedTroopIds = Lists.newArrayList();
    	
        while (!mapNode.getWaitingAttackTroops().isEmpty()) {
            long firstTroopId = mapNode.getWaitingAttackTroops().keySet().iterator().next();
            long firstUserId = mapNode.getWaitingAttackTroops().get(firstTroopId);
            LegendWarTroop firstTroopInfo = LegendTroopService.instance.getTroopInfo(firstTroopId);
            if (isEnemy(firstTroopInfo, mapNode)) {
                boolean isRallyAttack = firstTroopInfo.isRallyTroop();
                List<LegendWarTroop> attackTroops = new ArrayList<LegendWarTroop>();
                attackTroops.add(firstTroopInfo);
                for (long troopId : mapNode.getWaitingAttackTroops().keySet()) {
                    long userId = mapNode.getWaitingAttackTroops().get(troopId);
                    LegendWarTroop troopInfo = LegendTroopService.instance.getTroopInfo(troopId);
                    if (!isEnemy(troopInfo, firstTroopInfo) && !hasUserTroop(attackTroops, troopInfo.getUserId())) {
                        if (!isRallyAttack && !troopInfo.isRallyTroop()) {
                            attackTroops.add(troopInfo);
                        }
                    }
                }
                LegendBattleService.instance.startBattle(mapNode);
                LegendBattleService.instance.joinBattle(attackTroops, mapNode, watingAttackRemovedTroopIds);
                break;
            } else {
                LegendTroopService.instance.enterNode(firstTroopInfo, mapNode);
            }
        }
    }

    public boolean needWaitBattle(LegendWarTroop troopInfo, LegendMapNode mapNode) {
        if (mapNode.isInBattle()) {
            LegendBattle battle = WorldLegendBattleManager.getInstance(troopInfo.getWarId()).getBattleRead(mapNode.getBattleId());
            if (battle.getCurrentJoinedTroopIds().contains(troopInfo.getId())) {
                LoggerService.debug("ignore joined troop in needWaitBattle {} user {} node {}", troopInfo.getId(), troopInfo.getUserId(), mapNode.getId());
                return false;
            }
            boolean canJoin = false;
            if (troopInfo.getId() == battle.getFirstAttackerTroopId()) {
                canJoin = true;
            } else if (troopInfo.getUserId() == mapNode.getUserId() && mapNode.isCity()) {
                canJoin = true;
            } else {
                boolean joined = false;
                for (BattleTroopData troopData : battle.getCurrentJoinedTroopDataList()) {
                    if (troopData.troopId == LegendWarTroop.NPC_TROOP_ID && mapNode.isLegendMonster()) {
                        continue;
                    }
                    if (troopData.troopId == LegendWarTroop.NPC_TROOP_ID && mapNode.isNpc5()) {
                        continue;
                    }
                    LegendWarTroop joinedTroop = LegendTroopService.instance.getTroopInfo(troopData.troopId);
                    if (joinedTroop == null) {
                        LoggerService.error("troop {} not found in needWaitBattle", troopData.troopId);
                        continue;
                    }
                    if (joinedTroop.getUserId() == troopInfo.getUserId()) {
                        joined = true;
                    }
                }
                if (!isEnemy(troopInfo, mapNode) && !mapNode.isNpc5()) {
                    canJoin = !joined;
                }
                if (!isEnemy(troopInfo.getUserId(), battle.getFirstAttackerId())) {
                    canJoin = !joined && !battle.isRallyBattle() && !troopInfo.isRallyTroop();
                }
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

    public boolean isAttacking(LegendWarTroop troopInfo) {
        LegendMapNode mapNode = LegendMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
        return (isEnemy(troopInfo, mapNode) || troopInfo.isRallyTroop()) && !mapNode.isNpc();
    }

    public void addBattleTechEffectValue(LegendUserInfo userInfo, Map<Integer, Integer> techEffects, TechEffectType type) {
        Integer value = LegendService.instance.getUserEffectValue(userInfo.getId(), type);
        GameUtility.add(techEffects, type.id(), value);
    }

    public List<Integer> getBattleEffects(long userId) {
        LegendUserInfo userInfo = LegendService.instance.findLegendUser(userId);
        Map<Integer, Integer> effects = new HashMap<Integer, Integer>();

        for (TechEffectType type : TechEffectType.titanSpecialEffectTypes) {
            addBattleTechEffectValue(userInfo, effects, type);
        }
        
        for (TechEffectType type : TechEffectType.battleEffectTypes) {
            addBattleTechEffectValue(userInfo, effects, type);
        }
        int attValue = LegendService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.battleAtt);
        for (TechEffectType type : TechEffectType.attTypes) {
            GameUtility.add(effects, type.id(), attValue);
        }
        int defValue = LegendService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.battleDef);
        for (TechEffectType type : TechEffectType.defTypes) {
            GameUtility.add(effects, type.id(), defValue);
        }
        int hpValue = LegendService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.battleHp);
        for (TechEffectType type : TechEffectType.hpTypes) {
            GameUtility.add(effects, type.id(), hpValue);
        }
        
        int titanAttValue = LegendService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.TitanAllAttack);
        for (TechEffectType type : TechEffectType.titanAttTypes) {
            GameUtility.add(effects, type.id(), titanAttValue);
        }
        int titanDefValue = LegendService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.TitanAllDefend);
        for (TechEffectType type : TechEffectType.titanDefTypes) {
            GameUtility.add(effects, type.id(), titanDefValue);
        }
        int titanHpValue = LegendService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.TitanAllHp);
        for (TechEffectType type : TechEffectType.titanHpTypes) {
            GameUtility.add(effects, type.id(), titanHpValue);
        }
        
        for (TechEffectType type : TechEffectType.pvpBattleEffectTypes) {
            addBattleTechEffectValue(userInfo, effects, type);
        }
        
        List<Integer> ret = new ArrayList<Integer>();
        for (Entry<Integer, Integer> entry : effects.entrySet()) {
            ret.add(entry.getKey());
            ret.add(entry.getValue());
        }
        return ret;
    }
    
    public List<Integer> getAttackOtherCityBattleEffects(long userId) {
        LegendUserInfo userInfo = LegendService.instance.findLegendUser(userId);
        List<Integer> list = this.getBattleEffects(userId);

        Map<Integer, Integer> effects = GameUtility.convertIntListToMap(list);
        int hpValue = LegendService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.battleAttackerHp);
        if (hpValue != 0) {
            for (TechEffectType type : TechEffectType.hpTypes) {
                GameUtility.add(effects, type.id(), hpValue);
            }
        }
        
        int attValue = LegendService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.battleAttackerAtt);
        if (attValue != 0) {
            for (TechEffectType type : TechEffectType.attTypes) {
                GameUtility.add(effects, type.id(), attValue);
            }
        }

        int defValue = LegendService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.battleAttackerDef);
        if (defValue != 0) {
            for (TechEffectType type : TechEffectType.defTypes) {
                GameUtility.add(effects, type.id(), attValue);
            }
        }
        
        return GameUtility.convertMapToIntList(effects);
    }

    public List<Integer> getDefenceSelfCityBattleEffects(long userId) {
        LegendUserInfo userInfo = LegendService.instance.findLegendUser(userId);
        List<Integer> list = this.getBattleEffects(userId);

        Map<Integer, Integer> effects = GameUtility.convertIntListToMap(list);
        int hpValue = LegendService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.battleDefenderHp);
        if (hpValue != 0) {
            for (TechEffectType type : TechEffectType.hpTypes) {
                GameUtility.add(effects, type.id(), hpValue);
            }
        }

        int attValue = LegendService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.battleDefenderAtt);
        if (attValue != 0) {
            for (TechEffectType type : TechEffectType.attTypes) {
                GameUtility.add(effects, type.id(), attValue);
            }
        }

        for (TechEffectType effectType : new TechEffectType[] { TechEffectType.battleTowerSpellCD, TechEffectType.battleTowerSpellAttack,
                TechEffectType.battleCityDefence ,TechEffectType.tqtb,TechEffectType.weak,TechEffectType.defenceWeak}) {
            int value = LegendService.instance.getUserEffectValue(userInfo.getId(), effectType);
            if (value != 0) {
                GameUtility.add(effects, effectType.id(), value);
            }
        }
        
        return GameUtility.convertMapToIntList(effects);
    }

    public LegendBattleResult finishBattle(LegendBattle battle) {
        LegendBattleResult battleResult = LegendBattleResultService.instance.processBattle(battle);
        LegendBattleResultService.instance.processPvpResult(battleResult);
        LegendMapNode mapNode = LegendMapNodeManager.getInstance(battle.getWarId()).getMapNodeWrite(battle.getNodeId());
        // 防守方先处理，确定中立节点所属关系
        List<LegendWarTroop> troops = new ArrayList<LegendWarTroop>();
        for (LegendWarTroop troopInfo : battleResult.troops) {
            if (battleResult.defenders.contains(troopInfo.getUserId())) {
                troops.add(troopInfo);
            }
        }
        for (LegendWarTroop troopInfo : battleResult.troops) {
            if (battleResult.attackers.contains(troopInfo.getUserId())) {
                troops.add(troopInfo);
            }
        }
        for (LegendWarTroop troopInfo : troops) {
            if (troopInfo.getSoldiers().isEmpty()) {
                LegendTroopService.instance.safeRemove(troopInfo);
            } else if (battleResult.retreatUserIds.contains(troopInfo.getUserId())) {
                LegendTroopService.instance.withdraw(troopInfo);
            } else {
                LegendUserInfo troopUserInfo = LegendService.instance.findLegendUser(troopInfo.getUserId());
                boolean isEnemyNode = LegendBattleService.instance.isEnemy(troopUserInfo, mapNode);
                boolean isDefender = battleResult.defenders.contains(troopUserInfo.getId());
                boolean win = (isDefender && !battleResult.isAttackerWin) || (!isDefender && battleResult.isAttackerWin);
                try {
                    if (mapNode.isResourceNode() || mapNode.isNpc9()) {
                        if (!win) {
                            LegendTroopService.instance.withdraw(troopInfo);
                        } else {
                            LegendTroopService.instance.enterNode(troopInfo, mapNode);
                        }
                    } else {
                        if (isEnemyNode) {
                            LegendTroopService.instance.withdraw(troopInfo);
                        } else {
                            LegendTroopService.instance.enterNode(troopInfo, mapNode);
                        }
                    }
                } catch (Exception e) {
                    LoggerService.debug("troop {} user {} enter node {} failed after battle {}", troopInfo.getId(), troopInfo.getUserId(), mapNode.getId(), battle.getId());
                    LegendTroopService.instance.withdraw(troopInfo);
                }
            }
        }
        if (battle.isQuickFight()) {
            LegendBattleResultService.instance.sendQuickFightResult(battle.getFirstAttackerTroopId(), mapNode, battleResult.isAttackerWin);
        }
        LegendBattleService.instance.startWaitingAttack(mapNode, battle.getId());
        return battleResult;
    }

    // boss现在正在节点上,并且当前的boss战是有效的
    public boolean hasValidBossAttacking(LegendMapNode mapNode) {
        boolean ret = false;
        return ret;

    }

    public void checkBattleIsFailed(LegendMapNode mapNode) {
        if (mapNode.isInBattle()) {
            LegendBattle battle = WorldLegendBattleManager.getInstance(mapNode.getWarId()).getBattleRead(mapNode.getBattleId());
            if (battle == null || Time.nowLong() - battle.getFinishTime() > 60000 + battle.getCurrentJoinedTroopDataList().size() * 3000) {
                LoggerService.error("found failed battle , id {}, node {}", new Object[] { mapNode.getBattleId(), mapNode.getUserId() });
                failBattle(mapNode.getId(), mapNode.getWarId());
            }
        }
    }

    public void failBattle(long nodeId, long warId) {
        LegendMapNode mapNode = LegendMapNodeManager.getInstance(warId).getMapNodeWrite(nodeId);
        LegendBattle battle = WorldLegendBattleManager.getInstance(mapNode.getWarId()).getBattleWrite(mapNode.getBattleId());
        if (battle != null) {
            battle.delete();
        }
        mapNode.setInBattle(false);
        mapNode.update();
        Map<Long, Long> troops = new HashMap<Long, Long>(mapNode.getMarchingTroops());
        for (long troopId : troops.keySet()) {
            LegendWarTroop troopInfo = LegendTroopService.instance.getTroopInfo(troopId);
            if (troopInfo != null) {
                try {
                    LegendTroopService.instance.withdraw(troopInfo);
                } catch (Exception e2) {
                    LegendTroopService.instance.safeRemove(troopInfo);
                    LoggerService.error("withdraw failed after battle finished failed, troop id " + troopInfo.getId() + ", user " + troopInfo.getUserId(), e2);
                }
            } else {
                LegendMapNodeTroopManager.removeMarchingTroop(nodeId, mapNode.getWarId(), troopId);
            }
        }
        troops = new HashMap<Long, Long>(mapNode.getDefendTroops());
        for (long troopId : troops.keySet()) {
            LegendWarTroop troopInfo = LegendTroopService.instance.getTroopInfo(troopId);
            if (troopInfo != null) {
                try {
                    LegendTroopService.instance.enterNode(troopInfo, mapNode);
                } catch (Exception e2) {
                    LegendTroopService.instance.safeRemove(troopInfo);
                    LoggerService.error("enter node failed after battle finished failed, troop id " + troopInfo.getId() + ", user " + troopInfo.getUserId(), e2);
                }
            } else {
                LegendMapNodeTroopManager.removeDefendingTroop(nodeId, mapNode.getWarId(), troopId);
            }
        }
    }

    public List<Integer> getFighterBattleInfoFromBattleResult(LegendBattleResult result, long userId) {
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
        return new ArrayList<Integer>();
    }

    public List<Integer> getTitanSkinInfoFromBattleResult(LegendBattleResult result, long userId) {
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
        return new ArrayList<Integer>();
    }

    public List<Integer> getTitanBattleInfoFromBattleResult(LegendBattleResult result, long userId) {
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
        return new ArrayList<Integer>();
    }

    public List<Integer> getBattleTechsFromBattleResult(LegendBattleResult result, long userId) {
        
        Map<Integer, Integer> battleTechMaps = Maps.newHashMap();
//        List<Integer> magcis = Lists.newArrayList(WorldLegendUserManager.getInstance().getUserRead(userId).getMagics());
//        for (int idx = 0; idx < magcis.size(); idx += 2) {
//            int gid = magcis.get(idx);
//            int lvl = magcis.get(idx + 1);
//            WarriorMagicSkillLevelConf levelConf = WarriorMagicSkillConfManager.instance.getConf(gid, lvl);
//            if (levelConf != null) {
//                int newValue = levelConf.getEffectValue1();
//                if (battleTechMaps.containsKey(levelConf.getEffectGid())) {
//                    newValue += battleTechMaps.get(levelConf.getEffectGid());
//                }
//                battleTechMaps.put(levelConf.getEffectGid(), newValue);
//            }
//        }
        if (result.battle != null && result.battle.getFinalBattleData() != null) {
            BattleData data = result.battle.getFinalBattleData();

            for (BattleTroopData t : data.marchingTroops) {
                if (t.userView != null && t.userView.id == userId) {
                    battleTechMaps = GameUtility.add(battleTechMaps, GameUtility.convertIntListToMap(t.userView.battleTechs));
                    return GameUtility.convertMapToIntList(battleTechMaps);
                }
            }
            for (BattleTroopData t : data.enteringTroops) {
                if (t.userView != null && t.userView.id == userId) {
                    battleTechMaps = GameUtility.add(battleTechMaps, GameUtility.convertIntListToMap(t.userView.battleTechs));
                    return GameUtility.convertMapToIntList(battleTechMaps);
                }
            }
            for (BattleTroopData t : data.joinedTroopDataList) {
                if (t.userView != null && t.userView.id == userId) {
                    battleTechMaps = GameUtility.add(battleTechMaps, GameUtility.convertIntListToMap(t.userView.battleTechs));
                    return GameUtility.convertMapToIntList(battleTechMaps);
                }
            }
        }
        return new ArrayList<Integer>();
    }

    public void finishLegendMonsterBattle(LegendBattle battle) {
        LegendBattleResult battleResult = LegendBattleResultService.instance.processBattle(battle);

        LegendOptimizeManager.sendGetBattleResultMessage(battle, battleResult);

        LegendActNode npcNode = (LegendActNode) battleResult.mapNode;
        NpcConf conf = NpcConfManager.getInstance().getNpcConfig(npcNode.getGid(), npcNode.getLevel());
        if(conf == null){
            LoggerService.error("finishLegendMonsterBattle npcNode.getGid() : {}", npcNode.getGid());
        }
        NpcBattleResult npcBattleResult = LegendBattleResultService.instance.processActivityNpcResult(battle, battleResult, conf);
        Set<Long> attackers = battleResult.attackers;
        long firstAttackerId = attackers.iterator().next();
        LegendUserInfo firstAttacker = LegendService.instance.findLegendUser(firstAttackerId);
        if (battle.isQuickFight()) {
            LegendBattleResultService.instance.sendQuickFightResult(battle.getFirstAttackerId(), npcNode, battleResult.isAttackerWin);
        }

        WarriorConf warriorConf = npcBattleResult.wrriorConf;
        int bossLeftHp = npcBattleResult.getBossLeftHp();
        long totalHp = warriorConf.getHp();

        int totalDamageScore = 0;
        for (long v : npcBattleResult.damageScoreMap.values()) {
            totalDamageScore += v;
        }

        List<Long> mailUsers = Lists.newArrayList();
        Map<Long, Long> mailDamageScoreMap = Maps.newHashMap();
        Map<Long, Long> mailPersentMap = Maps.newHashMap();
        Map<Long, List<Reward>> mailRewardsMap = Maps.newHashMap();
        for (LegendWarTroop troopInfo : battleResult.troops) {
            long userId = troopInfo.getUserId();
            long damageScore = 0;
            long damagePersent = 0;
            if (npcBattleResult.damageScoreMap.containsKey(userId)) {
                damageScore = npcBattleResult.damageScoreMap.get(userId);
                // 精确到小数点3位
                damagePersent = (int) Math.round(npcBattleResult.userDamageMap.get(userId) * 1000);
                int score = (int) Math.ceil(npcBattleResult.userDamageMap.get(userId) * LegendWarKillConfManager.getKillMonsterScore(npcNode.getLevel()));
                List<Reward> rewards = Lists.newArrayList();
                rewards.add(new Reward(GlobalType.lwScore.id(), 0, score));
                mailUsers.add(userId);
                mailDamageScoreMap.put(userId, damageScore);
                mailPersentMap.put(userId, damagePersent);
                mailRewardsMap.put(userId, rewards);
            }
            if (battleResult.retreatUserIds.contains(userId)) {
                LegendTroopService.instance.withdraw(troopInfo);
            } else {
                if (troopInfo.getSoldiers().isEmpty()) {
                    LegendTroopService.instance.safeRemove(troopInfo);
                } else {
                    LegendTroopService.instance.withdraw(troopInfo);
                }
            }
        }

        LegendMailService.instance.sendActivityBossMail(mailUsers, mailDamageScoreMap, warriorConf.getHp(), mailPersentMap, conf.getSoldierGid(), npcNode.getLevel(), battleResult, mailRewardsMap,
                bossLeftHp, totalHp);

        if (battleResult.isAttackerWin) {
            LegendNpcService.instance.deleteNpcAct(npcNode);
            LoggerService.debug("attack monster act sucess");
        } else {
            LoggerService.debug("attack monster act not dead left rate : {}" , npcBattleResult.bossLeftHpRate);
            double leftHp = 0;
            leftHp = npcBattleResult.bossLeftHpRate;
//            if (npcBattleResult.bossLeftHpMap != null && !npcBattleResult.bossLeftHpMap.isEmpty()) {
//                leftHp = npcBattleResult.bossLeftHpMap.values().iterator().next();
//            }
            LegendNpcService.instance.updateNpcAct(npcNode, leftHp);
            LegendBattleService.instance.startWaitingAttack(npcNode);
        }
    }
    
    private CityBattleRole getCityBattleRole(LegendMapNode mapNode, long troopUserId) {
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
        }else {
            return CityBattleRole.none;
        }
    }

}
