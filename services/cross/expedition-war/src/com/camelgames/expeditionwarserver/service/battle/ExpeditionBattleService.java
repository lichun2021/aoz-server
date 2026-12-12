package com.camelgames.expeditionwarserver.service.battle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.lang.StringUtils;

import com.alibaba.fastjson.JSON;
import com.camelgames.doomsdayserver.BattleSeedGenerator;
import com.camelgames.doomsdayserver.GameEnums.BattleFieldPosition;
import com.camelgames.doomsdayserver.GameEnums.BattleType;
import com.camelgames.doomsdayserver.GameEnums.CityBattleRole;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionUserInfo;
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
import com.camelgames.doomsdayserver.service.battle.TroopFormation;
import com.camelgames.expeditionwarserver.GameStorageManager;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarTroop;
import com.camelgames.expeditionwarserver.rpc.ExpeditionCommonResponse;
import com.camelgames.expeditionwarserver.rpc.RequestContext;
import com.camelgames.expeditionwarserver.schedule.ExpeditionBattleFightEvent;
import com.camelgames.expeditionwarserver.schedule.ExpeditionFinishBattleEvent;
import com.camelgames.expeditionwarserver.schedule.ExpeditionScheduleEventManager;
import com.camelgames.expeditionwarserver.service.ExpeditionOptimizeManager;
import com.camelgames.expeditionwarserver.service.ExpeditionRallyService;
import com.camelgames.expeditionwarserver.service.ExpeditionService;
import com.camelgames.expeditionwarserver.service.ExpeditionSystemConfigService;
import com.camelgames.expeditionwarserver.service.ExpeditionTroopService;
import com.camelgames.expeditionwarserver.service.ExpeditionViewService;
import com.camelgames.expeditionwarserver.service.LoggerService;
import com.camelgames.expeditionwarserver.world.ExpeditionBattle;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNode;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNodeManager;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNodeTroopManager;
import com.camelgames.expeditionwarserver.world.ExpeditionMarchingTroop;
import com.camelgames.expeditionwarserver.world.ExpeditionMarchingTroopManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionBattleManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionMessageManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionUser;
import com.camelgames.expeditionwarserver.world.WorldExpeditionUserManager;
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

public class ExpeditionBattleService {
    public static ExpeditionBattleService instance;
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

    public ExpeditionBattleService() {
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

    public void joinBattle(ExpeditionWarTroop troopInfo, ExpeditionMapNode mapNode) {
        List<ExpeditionWarTroop> troops = new ArrayList<ExpeditionWarTroop>();
        troops.add(troopInfo);
        if (troopInfo.isRallyLeader()) {
            troops.addAll(ExpeditionRallyService.instance.getPartnerTroops(troopInfo));
        }

        joinBattle(troops, mapNode, null);
    }

    public void joinBattle(List<ExpeditionWarTroop> troopInfos, ExpeditionMapNode mapNode, List<Long> watingAttackRemovedTroopIds) {
        ExpeditionBattle battle = WorldExpeditionBattleManager.getInstance(mapNode.getWarId()).getBattleWrite(mapNode.getBattleId());
        boolean needFight = false;
        for (ExpeditionWarTroop troopInfo : troopInfos) {
            if (battle.getCurrentJoinedTroopIds().contains(troopInfo.getId())) {
                LoggerService.debug("ignore joined troop in joinBattle {} user {} node {}", troopInfo.getId(), troopInfo.getUserId(), mapNode.getId());
                continue;
            }
            needFight = true;
            if (battle.getCurrentJoinedTroopIds().isEmpty() && troopInfo.getEndMarchTime() > battle.getStartTime()) { // 修正到达时间有误差导致快速战斗无法获取进攻方部队的问题
                LoggerService.info("troop {} end march time < battle start time", troopInfo.getId());
                troopInfo.setEndMarchTime(battle.getStartTime());
                ExpeditionTroopService.instance.update(troopInfo);
            }
            ExpeditionMapNodeTroopManager.removeWaitingAttackTroop(mapNode.getId(), mapNode.getWarId(), troopInfo.getId(), watingAttackRemovedTroopIds);
            if (ExpeditionBattleService.instance.isEnemy(troopInfo, mapNode)) {
                if (battle.getFirstAttackerId() == UserInfo.NO_USER) {
                    battle.setFirstAttackerId(troopInfo.getUserId());
                    battle.setFirstAttackerTroopId(troopInfo.getId());
                    
                    long lastPathNode = troopInfo.getFromNodeId();
                    battle.setFirstAttackerPosX(ExpeditionMapNode.idToX(lastPathNode));
                    battle.setFirstAttackerPosY(ExpeditionMapNode.idToY(lastPathNode));
                    
                    if (troopInfo.isRallyTroop()) {
                        battle.setType(BattleType.rally);
                    } else {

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

    public void waitBattle(ExpeditionWarTroop troopInfo) {
        waitBattle(Lists.newArrayList(troopInfo));
    }

    public void waitBattle(List<ExpeditionWarTroop> troopInfos) {
        for (ExpeditionWarTroop troopInfo : troopInfos) {
            ExpeditionTroopService.instance.setTroopStatus(troopInfo, TroopStatus.waitingAttack);
            ExpeditionTroopService.instance.addWaitingAttackTroopInNode(troopInfo);
        }
    }

    public RPCWatchBattle.Response watchBattle(long watcherUserId, ExpeditionMapNode cityNode) {
        ExpeditionBattle battle = WorldExpeditionBattleManager.getInstance(cityNode.getWarId()).getBattleRead(cityNode.getBattleId());
        if (battle == null) {
            cityNode = ExpeditionMapNodeManager.getInstance(cityNode.getWarId()).getMapNodeWrite(cityNode.getId());
            cityNode.setInBattle(false);
            cityNode.update();
            return null;
        } else {
            WorldExpeditionBattleManager.getInstance(cityNode.getWarId()).addWatcher(cityNode.getBattleId(), watcherUserId);
            WorldExpeditionUser user = WorldExpeditionUserManager.getInstance().getUserWrite(watcherUserId);
            user.addWatchBattleId(battle.getId());
            user.update();

            RPCWatchBattle.Response ret = WorldExpeditionBattleManager.getInstance(cityNode.getWarId()).getWatchBattleCache(battle.getId());
            if (ret == null || Time.nowInt() - ret.createTime > 2) {
                ret = new RPCWatchBattle.Response();
                ret.battleData = battle.getCurrentBattleData().copy();
//                ret.battleData.joinedTroopDataList = null;
                if (!ExpeditionSystemConfigService.instance.isWatchBattleOptimize()) {
                    //这个是历史代码，理论上watchBattle可以直接用 battle.getCurrentBattleData()中缓存的marchingTroops数据，不需要到数据库重新去获取                    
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

                ret.x = ExpeditionMapNode.idToX(cityNode.getId());
                ret.y = ExpeditionMapNode.idToY(cityNode.getId());
                ret.createTime = Time.nowInt();
                
                ret.battleData.marchingTroops = allTroopData;
                
                ExpeditionViewService.instance.fillResponseMessage(ret);
                WorldExpeditionBattleManager.getInstance(cityNode.getWarId()).setWatchBattleCache(battle.getId(), ret);
                LoggerService.debug("set watchbattle cache {} {}", battle.getId(), watcherUserId);
            } else {
                LoggerService.debug("reuse watchbattle cache {} {}", battle.getId(), watcherUserId);
            }

            WorldExpeditionMessageManager.instance.sendToUser(watcherUserId, ret);
            return ret;
        }
    }

    public ExpeditionBattle startBattle(ExpeditionMapNode mapNode) {
        mapNode = ExpeditionMapNodeManager.getInstance(mapNode.getWarId()).getMapNodeWrite(mapNode.getId());
        long startTime = Time.nowLong();
        ExpeditionBattle battle = mapNode.createBattle();
        battle.setStartTime(startTime);
        battle.setInitRandomSeed((int) (startTime % (30 * 24 * 3600) + battle.hashCode()));
        battle.setBattleSeed(BattleSeedGenerator.createRandomSeed());
        battle.setCurrentBattleData(this.createInitBattleData(mapNode, battle));
        battle.setFirstDefenderId(mapNode.getUserId());
        battle.create();
        mapNode.setInBattle(true);
        mapNode.update();

        if (mapNode.isCity()) {
            ExpeditionTroopService.instance.createCityDefenceTroop(mapNode);
        }
        for (ExpeditionWarTroop troopInfo : ExpeditionTroopService.instance.getDefendTroopList(mapNode.getId(), mapNode.getWarId())) {
            ExpeditionTroopService.instance.setTroopStatus(troopInfo, TroopStatus.battle);
        }
        LoggerService.debug("battle {} started", battle.getId());
        return battle;
    }

    public Map<Long, ViewUserSimple> getBattleUserList(List<BattleTroopData> armies, ExpeditionBattle battle, ExpeditionMapNode node) {
        Map<Long, ViewUserSimple> ret = new HashMap<Long, ViewUserSimple>();
        for (BattleTroopData army : armies) {
            long userId = army.userId;
            ViewUserSimple view = null;
            if (ExpeditionSystemConfigService.instance.isWatchBattleOptimize() && army.userView != null) {
                //这个函数只在watchBattle的时候调用，并不需要实时去刷新相关的玩家数据，在army中包含的是服务器上一次fight的缓存，理论上应该够用了                
                view = army.userView;
            } else {
                ExpeditionWarTroop troopInfo = ExpeditionTroopService.instance.getTroopInfo(army.troopId);
                if(troopInfo == null) {
                	LoggerService.debug("getBattleUserList troopInfo is null userId:{},troopId:{}",userId,army.troopId);
                	continue;
                }
                if (userId == UserInfo.NPC_USER) {
                    if (battle.isLegendMonster() || battle.isWaterMonster()) {
                        view = army.userView;
                    } else {
                        view = ExpeditionViewService.instance.createNpcView(userId);
                        view.x = ExpeditionMapNode.idToX(troopInfo.getFromNodeId());
                        view.y = ExpeditionMapNode.idToY(troopInfo.getFromNodeId());
                        view.armySourceId = army.armySourceId;
                        view.name = army.userView.name;
                    }
                } else {
                    CityBattleRole role = getCityBattleRole(node, troopInfo.getUserId());
                    view = ExpeditionViewService.instance.createBattleUserView(userId, role);
                }
            }
            ret.put(army.userId, view);
        }
        return ret;
    }

    private List<BattleTroopData> getArmyDataList(ExpeditionMapNode mapNode, List<Long> watingAttackRemovedTroopIds) {
        ExpeditionBattle battle = WorldExpeditionBattleManager.getInstance(mapNode.getWarId()).getBattleRead(mapNode.getBattleId());

        List<BattleTroopData> ret = new ArrayList<BattleTroopData>();
        List<ExpeditionWarTroop> troopInfos = new ArrayList<ExpeditionWarTroop>();
        for (ExpeditionWarTroop troopInfo : ExpeditionTroopService.instance.getDefendTroopList(mapNode.getId(), mapNode.getWarId())) {
            if (!battle.getCurrentJoinedTroopIds().contains(troopInfo.getId())) {
                troopInfos.add(troopInfo);
            }
        }
        GameUtility.randomSort(troopInfos);
        LoggerService.debug("get army list, node {}, marching troop {}", new Object[] { mapNode.getId(), JsonUtils.toString(mapNode.getMarchingTroops()) });
        
        List<ExpeditionWarTroop> marchingTroopsA = Lists.newArrayList(); // 已经从watingAttack中移出的marchingTroopsA
        List<ExpeditionWarTroop> marchingTroopsB = Lists.newArrayList(); // 未从watingAttack中移出的marchingTroopsB
        
        
        for (long troopId : mapNode.getMarchingTroops().keySet()) {
            ExpeditionWarTroop troopInfo = ExpeditionTroopService.instance.getTroopInfo(troopId);
            if (troopInfo != null) {
            	if (watingAttackRemovedTroopIds != null && watingAttackRemovedTroopIds.contains(troopInfo.getId())) {
                    marchingTroopsA.add(troopInfo);
                } else {
                    marchingTroopsB.add(troopInfo);
                }
            } else {
                LoggerService.debug("troop {} not found in getArmyDataList ", troopId);
            }
        }
        Collections.sort(marchingTroopsA, new Comparator<ExpeditionWarTroop>() {
            @Override
            public int compare(ExpeditionWarTroop o1, ExpeditionWarTroop o2) {
                return Long.compare(o1.getEndMarchTime(), o2.getEndMarchTime());
            }
        });
        Collections.sort(marchingTroopsB, new Comparator<ExpeditionWarTroop>() {
            @Override
            public int compare(ExpeditionWarTroop o1, ExpeditionWarTroop o2) {
                return Long.compare(o1.getEndMarchTime(), o2.getEndMarchTime());
            }
        });
        
        List<ExpeditionWarTroop> marchingTroops = new ArrayList<ExpeditionWarTroop>();
        marchingTroops.addAll(marchingTroopsA);
        marchingTroops.addAll(marchingTroopsB);
        
        for (ExpeditionWarTroop troopInfo : marchingTroops) {
            if (troopInfo.getId() != battle.getFirstAttackerTroopId()) {
                continue;
            }
            if (!battle.getCurrentJoinedTroopIds().contains(troopInfo.getId())) {
                troopInfos.add(troopInfo);
                if (troopInfo.isRallyLeader()) {
                    troopInfos.addAll(ExpeditionRallyService.instance.getPartnerTroops(troopInfo));
                }
            }
        }

        for (ExpeditionWarTroop troopInfo : marchingTroops) {
            if (troopInfo.getId() == battle.getFirstAttackerTroopId()) {
                continue;
            }
            boolean canJoin = false;

            if (!battle.getCurrentJoinedTroopIds().contains(troopInfo.getId())) {
                if (troopInfo.getUserId() == mapNode.getUserId() && mapNode.isCity()) {
                    canJoin = true;
                } else {
                    boolean joined = false;
                    for (ExpeditionWarTroop joinedTroop : troopInfos) {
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
                    troopInfos.addAll(ExpeditionRallyService.instance.getPartnerTroops(troopInfo));
                }
            }
        }

        List<Long> excludeTroopId = new ArrayList<>();
        for (ExpeditionWarTroop troopInfo : troopInfos) {
            if (mapNode.getWaitingAttackTroops().containsKey(troopInfo.getId())) {
                excludeTroopId.add(troopInfo.getId());
                if (troopInfo.isRallyTroop()) {
                    for (ExpeditionWarTroop troop : ExpeditionRallyService.instance.getPartnerTroops(troopInfo)) {
                        excludeTroopId.add(troop.getId());
                    }
                }
            }
        }

        for (ExpeditionWarTroop troopInfo : troopInfos) {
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
        return ret;
    }

    public BattleTroopData buildBattleTroopDataInSpeedUp(ExpeditionBattle battle, ExpeditionWarTroop troopInfo) {
        int arrivedFrame = (int) Math.max(0, ((troopInfo.getEndMarchTime() - battle.getStartTime()) / ConstantConfig.battle_frame_time));
        BattleTroopData troopData = new BattleTroopData();
        troopData.arriveFrame = arrivedFrame;
        troopData.troopId = troopInfo.getId();
        troopData.userId = troopInfo.getUserId();
        return troopData;
    }

    public BattleTroopData buildBattleTroopData(ExpeditionBattle battle, ExpeditionMapNode mapNode, ExpeditionWarTroop troopInfo) {
        int armyId = getArmyId(battle.getCurrentBattleData(), troopInfo);
        long arrivedTime = troopInfo.getEndMarchTime();
        int arrivedFrame = (int) Math.max(0, ((troopInfo.getEndMarchTime() - battle.getStartTime()) / ConstantConfig.battle_frame_time));
        TroopFormation formation = new TroopFormation(troopInfo.getUserId(), troopInfo.getSoldiers(), troopInfo.isRallyTroop());
        WorldExpeditionUser user = WorldExpeditionUserManager.getInstance().getUserRead(troopInfo.getUserId());
        long armySourceId = user.getBattleArmySourceId();
        BattleTroopData troopData = new BattleTroopData();
        troopData.troopId = troopInfo.getId();
        troopData.userId = troopInfo.getUserId();
        CityBattleRole role = getCityBattleRole(mapNode, troopInfo.getUserId());
        troopData.userView = ExpeditionViewService.instance.createBattleUserView(troopInfo.getUserId(),role, troopInfo.getFighterId(),troopInfo.getItemGids());
        troopData.armyId = armyId;
        troopData.armySourceId = armySourceId;
        troopData.arriveTime = arrivedTime;
        troopData.arriveFrame = arrivedFrame;
        troopData.isAttack = isEnemy(troopInfo, mapNode);
        BattleFieldPosition pos = isEnemy(troopInfo, mapNode) ? BattleFieldPosition.bottom : BattleFieldPosition.top;
        formation.buildData(troopData, pos);
        return troopData;
    }

    public void fight(ExpeditionBattle battle, List<Long> watingAttackRemovedTroopIds) {
        battle = WorldExpeditionBattleManager.getInstance(battle.getWarId()).getBattleWrite(battle.getId());
        ExpeditionMapNode mapNode = ExpeditionMapNodeManager.getInstance(battle.getWarId()).getMapNodeWrite(battle.getNodeId());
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
        BattleData battleData = ExpeditionBattleService.instance.createInitBattleData(mapNode, battle);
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
        for (ExpeditionWarTroop joinedTroop : getBattleJoinedTroopList(battle.getCurrentBattleData())) {
            if (joinedTroop.getStatus() != TroopStatus.battle) {
                ExpeditionTroopService.instance.setTroopStatus(joinedTroop, TroopStatus.battle);
            }
            joinedTroop.setEndBattleTime(battle.getFinishTime());
            ExpeditionTroopService.instance.update(joinedTroop);
        }
        // bug 集结部队到达目标节点后开始战斗,参与集结的部队显示倒计时为00:00
        for (ExpeditionWarTroop joinedTroop : getBattleJoinedTroopList(battle.getCurrentBattleData())) {
            if (joinedTroop.isRallyLeader()) {
                for (ExpeditionWarTroop partnerTroop : ExpeditionRallyService.instance.getPartnerTroops(joinedTroop)) {
                    ExpeditionCommonResponse.addUpdateView(partnerTroop.getUserId(), ExpeditionViewService.instance.createRallyTroopView(joinedTroop));
                }
            }
        }
        ExpeditionFinishBattleEvent event = null;
        if (quickFight) {
            event = new ExpeditionFinishBattleEvent(battle, 0);
        } else {
            event = new ExpeditionFinishBattleEvent(battle);
        }
        ExpeditionScheduleEventManager.instance.submit(event);

    }

    public List<ExpeditionWarTroop> getBattleJoinedTroopList(BattleData battleData) {
        List<ExpeditionWarTroop> ret = new ArrayList<ExpeditionWarTroop>();
        for (BattleTroopData troopData : battleData.joinedTroopDataList) {
            if (troopData.troopId == ExpeditionWarTroop.NPC_TROOP_ID) {
                continue;
            }
            ExpeditionWarTroop joinedTroop = ExpeditionTroopService.instance.getTroopInfo(troopData.troopId);
            if (joinedTroop == null) {
                LoggerService.debug("fight error troopId:{} is null, battleId:{}", troopData.troopId, battleData.id);
            } else {
                ret.add(joinedTroop);
            }
        }
        return ret;
    }

    private boolean checkQuickFight(ExpeditionBattle battle, List<BattleTroopData> troopDataList) {
        long mapNodeId = battle.getNodeId();
        ExpeditionMapNode mapNode = ExpeditionMapNodeManager.getInstance(battle.getWarId()).getMapNodeRead(mapNodeId);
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
                ExpeditionWarTroop troopInfo = ExpeditionTroopService.instance.getTroopInfo(troopData.troopId);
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

    private int getArmyId(BattleData initBattleData, ExpeditionWarTroop troopInfo) {
        ExpeditionUserInfo user = ExpeditionService.instance.findExpeditionUser(troopInfo.getUserId());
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
            boolean javaBattleEngine = ExpeditionSystemConfigService.instance.isOpenJavaBattleEngine();
            RPCBattleFight.Response response = javaBattleEngine
                    ? JavaBattleEngineWrapper.processFightRequest(request) : engineWrapper.processFightRequest(request);
            LoggerService.debug("fight request duration: " + (Time.nowLong() - time) + ", response " + response.toString());

            if (ExpeditionSystemConfigService.instance.enableDebugBattleEngineTest()) {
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

    public BattleData createInitBattleData(ExpeditionMapNode mapNode, ExpeditionBattle battle) {
        BattleData data = new BattleData();
        data.snapData.timeNotCounted = 0;
        data.snapData.itemId = 0;
        data.snapData.frameCount = 0;
        data.snapData.startTime = battle.getStartTime();
        data.snapData.randomSeed = battle.getBattleSeed();
        data.id = battle.getId();
        data.maxWarriorInBattle = ConstantConfig.max_warrior_in_battle;
        data.disableTech = false;
        return data;
    }

    public BattleReport getBattleReport(long id) {
        long realId = id / 10000;
        int serverId = (int) (id % 10000);
        JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
        return dbTool.get(BattleReport.class, realId);
    }

    public void removeMarchingArmyToBattle(ExpeditionMapNode node, ExpeditionMarchingTroop marchingTroop) {
        ExpeditionWarTroop troopInfo = ExpeditionTroopService.instance.getTroopInfo(marchingTroop.getId());
        if (troopInfo.getStatus() == TroopStatus.battle) {
            throw RPCExceptions.unknow();
        }

        ExpeditionBattle battle = WorldExpeditionBattleManager.getInstance(node.getWarId()).getBattleRead(node.getBattleId());
        if (battle.getWatcherIds().size() > 0) {
            ExpeditionBattleService.instance.deleteMarchingArmyToBattleWatcher(node, marchingTroop.getId());
        }

        if (battle.willJoin(marchingTroop.getId())) {
            ExpeditionScheduleEventManager.instance.submit(new ExpeditionBattleFightEvent(battle.getId(), 0));
        }
        WorldExpeditionBattleManager.getInstance(node.getWarId()).setWatchBattleCache(battle.getId(), null);
    }

    public void addMarchingArmyToBattleWatcher(ExpeditionMapNode toNode, long troopId, boolean fullData) {
        ExpeditionBattle battle = WorldExpeditionBattleManager.getInstance(toNode.getWarId()).getBattleRead(toNode.getBattleId());
        ExpeditionMarchingTroop troop = ExpeditionMarchingTroopManager.getInstance(toNode.getWarId()).getTroopRead(troopId);
        if (battle.getWatcherIds().size() > 0 && battle.getFinishTime() > troop.getEndMarchTime()) {
            ExpeditionWarTroop troopInfo = ExpeditionTroopService.instance.getTroopInfo(troop.getId());
            BattleTroopData armyData = null;
            if (fullData) {
                armyData = this.buildBattleTroopData(battle, toNode, troopInfo);
            } else {
                armyData = this.buildBattleTroopDataInSpeedUp(battle, troopInfo);
            }
            ExpeditionOptimizeManager.sendAddMarchingTroopMessage(battle, armyData, toNode);
        }
        WorldExpeditionBattleManager.getInstance(toNode.getWarId()).setWatchBattleCache(battle.getId(), null);
    }

    public void deleteMarchingArmyToBattleWatcher(ExpeditionMapNode toNode, long troopId) {
        ExpeditionBattle battle = WorldExpeditionBattleManager.getInstance(toNode.getWarId()).getBattleRead(toNode.getBattleId());
        ExpeditionMarchingTroop troop = ExpeditionMarchingTroopManager.getInstance(toNode.getWarId()).getTroopRead(troopId);
        if (battle.getWatcherIds().size() > 0 && battle.getFinishTime() > troop.getEndMarchTime()) {
            ExpeditionOptimizeManager.sendDeleteMarchingTroop(battle.getWatcherIds(), troop.getId(), battle.getId());
        }
        WorldExpeditionBattleManager.getInstance(toNode.getWarId()).setWatchBattleCache(battle.getId(), null);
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

        WorldExpeditionUser user1 = WorldExpeditionUserManager.getInstance().getUserRead(user1Id);
        WorldExpeditionUser user2 = WorldExpeditionUserManager.getInstance().getUserRead(user2Id);
        return !user1.hasAlliance() || !user2.hasAlliance() || user1.getAllianceId() != user2.getAllianceId();
    }

    public boolean isEnemy(ExpeditionUserInfo user, ExpeditionMapNode node) {
        return isEnemy(user.getId(), node);
    }

    public boolean isEnemy(long userId, ExpeditionMapNode node) {
        if (userId == UserInfo.NPC_USER) {
            return true;
        }
        if (userId == UserInfo.NO_USER) {
            return false;
        }
        WorldExpeditionUser user = WorldExpeditionUserManager.getInstance().getUserRead(userId);
        if (user == null) {
            return false;
        }
        return isEnemy(userId, node.getUserId());
    }

    public boolean isEnemy(ExpeditionWarTroop troopInfo, ExpeditionMapNode mapNode) {
        long userId = troopInfo.getUserId();
        if (userId == UserInfo.NPC_USER) {
            return isEnemy(userId, mapNode);
        } else {
            return isEnemy(troopInfo.getUserId(), mapNode);
        }
    }

    public boolean isEnemy(ExpeditionWarTroop troopInfo1, ExpeditionWarTroop troopInfo2) {
        return isEnemy(troopInfo1.getUserId(), troopInfo2.getUserId());
    }

    public RPCRetreatBattle.Response startRetreatBattle(ExpeditionBattle battle, ExpeditionMapNode mapNode, long userId) {
        battle = WorldExpeditionBattleManager.getInstance(battle.getWarId()).getBattleWrite(battle.getId());
        for (BattleRetreatUser quitingUser : battle.getRetreatUsers()) {
            if (quitingUser.userId == userId) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }
        }
        WorldExpeditionUser user = WorldExpeditionUserManager.getInstance().getUserRead(userId);
        BattleRetreatUser retreatUser = new BattleRetreatUser();
        retreatUser.time = Time.nowLong() + ConstantConfig.battle_retreat_time * Time.Second;
        retreatUser.frame = (int) ((retreatUser.time - battle.getStartTime()) / ConstantConfig.battle_frame_time);
        retreatUser.userId = userId;
        retreatUser.armySourceId = user.getBattleArmySourceId();
        battle.addRetreatUser(retreatUser);
        battle.update();
        ExpeditionScheduleEventManager.instance.submit(new ExpeditionBattleFightEvent(battle.getId(), retreatUser.time));
        List<Long> watchers = new ArrayList<Long>(battle.getWatcherIds());
        watchers.remove(userId);
        ExpeditionOptimizeManager.sendRetreatBattleMessage(watchers, retreatUser, mapNode);
        RPCRetreatBattle.Response response = ExpeditionViewService.instance.createRetreatBattleMessage(retreatUser, mapNode);
        return response;
    }

    public void unwatchBattle(long userId, long battleId) {
        WorldExpeditionUser user = WorldExpeditionUserManager.getInstance().getUserWrite(userId);
        WorldExpeditionBattleManager.getInstance(ExpeditionMapNode.getWarIdByBattleId(battleId)).removeWatcher(battleId, userId);
        user.removeWatchBattleId(battleId);
        user.update();
    }

    public void unwatchAllBattle(long userId) {
        WorldExpeditionUser user = WorldExpeditionUserManager.getInstance().getUserWrite(userId);
        List<Long> battleIds = Lists.newArrayList(user.getWatchBattleIds());
        for (long battleId : battleIds) {
            unwatchBattle(userId, battleId);
        }
    }

    public boolean hasAttacking(ExpeditionMapNode node) {
        if (!node.getRallyingTroops().isEmpty()) {
            return true;
        }
        boolean isEmptyExpeditionNode = node.getDefendTroops().isEmpty() && (node.isExpeditionBaseTower() || node.isExpeditionBuffTower() || node.isExpeditionMine() || node.isExpeditionWatchTower());
        if (isEmptyExpeditionNode && !node.getMarchingTroops().isEmpty()) {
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

    private boolean hasUserTroop(List<ExpeditionWarTroop> troops, long userId) {
        for (ExpeditionWarTroop troop : troops) {
            if (troop.getUserId() == userId) {
                return true;
            }
        }
        return false;
    }

    public void startWaitingAttack(ExpeditionMapNode mapNode, Long battleId) {
    	 if (battleId != null) {
             LoggerService.debug("battleId {} loopIdx waitingAttackTroops {}", battleId, JSON.toJSONString(mapNode.getWaitingAttackTroops()));
         }
         List<Long> watingAttackRemovedTroopIds = Lists.newArrayList();
        while (!mapNode.getWaitingAttackTroops().isEmpty()) {
            for (long troopId : mapNode.getWaitingAttackTroops().keySet()) {
                ExpeditionWarTroop troopInfo = ExpeditionTroopService.instance.getTroopInfo(troopId);
                if (ExpeditionTroopService.instance.isSameRealm(mapNode, troopInfo)) {
                    ExpeditionTroopService.instance.withdraw(troopInfo);
                }
            }
            if (mapNode.getWaitingAttackTroops().isEmpty()) {
                return;
            }

            long firstTroopId = mapNode.getWaitingAttackTroops().keySet().iterator().next();
            ExpeditionWarTroop firstTroopInfo = ExpeditionTroopService.instance.getTroopInfo(firstTroopId);
            if (isEnemy(firstTroopInfo, mapNode)) {
                boolean isRallyAttack = firstTroopInfo.isRallyTroop();
                List<ExpeditionWarTroop> attackTroops = new ArrayList<ExpeditionWarTroop>();
                attackTroops.add(firstTroopInfo);
                for (long troopId : mapNode.getWaitingAttackTroops().keySet()) {
                    long userId = mapNode.getWaitingAttackTroops().get(troopId);
                    ExpeditionWarTroop troopInfo = ExpeditionTroopService.instance.getTroopInfo(troopId);
                    if (!isEnemy(troopInfo, firstTroopInfo) && !hasUserTroop(attackTroops, troopInfo.getUserId())) {
                        if (!isRallyAttack && !troopInfo.isRallyTroop()) {
                            attackTroops.add(troopInfo);
                        }
                    }
                }
                ExpeditionBattleService.instance.startBattle(mapNode);
                ExpeditionBattleService.instance.joinBattle(attackTroops, mapNode, watingAttackRemovedTroopIds);
                break;
            } else {
                try {
                    ExpeditionTroopService.instance.enterNode(firstTroopInfo, mapNode);
                } catch (Exception e) {
                    LoggerService.debug("troop {} user {} enter node {} failed after battle in startWaitingAttack", firstTroopInfo.getId(), firstTroopInfo.getUserId(), mapNode.getId());
                    ExpeditionTroopService.instance.withdraw(firstTroopInfo);
                }
            }
        }
    }

    public boolean needWaitBattle(ExpeditionWarTroop troopInfo, ExpeditionMapNode mapNode) {
        if (mapNode.isInBattle()) {
            ExpeditionBattle battle = WorldExpeditionBattleManager.getInstance(troopInfo.getWarId()).getBattleRead(mapNode.getBattleId());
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
                    ExpeditionWarTroop joinedTroop = ExpeditionTroopService.instance.getTroopInfo(troopData.troopId);
                    if (joinedTroop == null) {
                        LoggerService.error("troop {} not found in needWaitBattle", troopData.troopId);
                        continue;
                    }
                    if (joinedTroop.getUserId() == troopInfo.getUserId()) {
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

    public boolean isAttacking(ExpeditionWarTroop troopInfo) {
        ExpeditionMapNode mapNode = ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
        return (isEnemy(troopInfo, mapNode) || troopInfo.isRallyTroop());
    }

    public void addBattleTechEffectValue(ExpeditionUserInfo userInfo, Map<Integer, Integer> techEffects, TechEffectType type) {
        Integer value = ExpeditionService.instance.getUserEffectValue(userInfo.getId(), type);
        GameUtility.add(techEffects, type.id(), value);
    }

    public List<Integer> getBattleEffects(long userId) {
        ExpeditionUserInfo userInfo = ExpeditionService.instance.findExpeditionUser(userId);
        Map<Integer, Integer> effects = new HashMap<Integer, Integer>();

        for (TechEffectType type : TechEffectType.titanSpecialEffectTypes) {
            addBattleTechEffectValue(userInfo, effects, type);
        }
        
        for (TechEffectType type : TechEffectType.battleEffectTypes) {
            addBattleTechEffectValue(userInfo, effects, type);
        }
        int attValue = ExpeditionService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.battleAtt);
        for (TechEffectType type : TechEffectType.attTypes) {
            GameUtility.add(effects, type.id(), attValue);
        }
        int defValue = ExpeditionService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.battleDef);
        for (TechEffectType type : TechEffectType.defTypes) {
            GameUtility.add(effects, type.id(), defValue);
        }
        int hpValue = ExpeditionService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.battleHp);
        for (TechEffectType type : TechEffectType.hpTypes) {
            GameUtility.add(effects, type.id(), hpValue);
        }
        
        int titanAttValue = ExpeditionService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.TitanAllAttack);
        for (TechEffectType type : TechEffectType.titanAttTypes) {
            GameUtility.add(effects, type.id(), titanAttValue);
        }
        int titanDefValue = ExpeditionService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.TitanAllDefend);
        for (TechEffectType type : TechEffectType.titanDefTypes) {
            GameUtility.add(effects, type.id(), titanDefValue);
        }
        int titanHpValue = ExpeditionService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.TitanAllHp);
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
        ExpeditionUserInfo userInfo = ExpeditionService.instance.findExpeditionUser(userId);
        List<Integer> list = this.getBattleEffects(userId);

        Map<Integer, Integer> effects = GameUtility.convertIntListToMap(list);
        int hpValue = ExpeditionService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.battleAttackerHp);
        if (hpValue != 0) {
            for (TechEffectType type : TechEffectType.hpTypes) {
                GameUtility.add(effects, type.id(), hpValue);
            }
        }
        
        int attValue = ExpeditionService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.battleAttackerAtt);
        if (attValue != 0) {
            for (TechEffectType type : TechEffectType.attTypes) {
                GameUtility.add(effects, type.id(), attValue);
            }
        }

        int defValue = ExpeditionService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.battleAttackerDef);
        if (defValue != 0) {
            for (TechEffectType type : TechEffectType.defTypes) {
                GameUtility.add(effects, type.id(), attValue);
            }
        }
        
        return GameUtility.convertMapToIntList(effects);
    }


    public List<Integer> getDefenceSelfCityBattleEffects(long userId) {
        ExpeditionUserInfo userInfo = ExpeditionService.instance.findExpeditionUser(userId);
        List<Integer> list = this.getBattleEffects(userId);

        Map<Integer, Integer> effects = GameUtility.convertIntListToMap(list);
        int hpValue = ExpeditionService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.battleDefenderHp);
        if (hpValue != 0) {
            for (TechEffectType type : TechEffectType.hpTypes) {
                GameUtility.add(effects, type.id(), hpValue);
            }
        }

        int attValue = ExpeditionService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.battleDefenderAtt);
        if (attValue != 0) {
            for (TechEffectType type : TechEffectType.attTypes) {
                GameUtility.add(effects, type.id(), attValue);
            }
        }

        for (TechEffectType effectType : new TechEffectType[] { TechEffectType.battleTowerSpellCD, TechEffectType.battleTowerSpellAttack,
                TechEffectType.battleCityDefence ,TechEffectType.tqtb,TechEffectType.weak,TechEffectType.defenceWeak}) {
            int value = ExpeditionService.instance.getUserEffectValue(userInfo.getId(), effectType);
            if (value != 0) {
                GameUtility.add(effects, effectType.id(), value);
            }
        }
        return GameUtility.convertMapToIntList(effects);
    }

    public ExpeditionBattleResult finishBattle(ExpeditionBattle battle) {
        ExpeditionBattleResult battleResult = ExpeditionBattleResultService.instance.processBattle(battle);
        ExpeditionBattleResultService.instance.processPvpResult(battleResult);
        ExpeditionMapNode mapNode = ExpeditionMapNodeManager.getInstance(battle.getWarId()).getMapNodeWrite(battle.getNodeId());
        // 防守方先处理，确定中立节点所属关系
        List<ExpeditionWarTroop> troops = new ArrayList<ExpeditionWarTroop>();
        for (ExpeditionWarTroop troopInfo : battleResult.troops) {
            if (battleResult.defenders.contains(troopInfo.getUserId())) {
                troops.add(troopInfo);
            }
        }
        for (ExpeditionWarTroop troopInfo : battleResult.troops) {
            if (battleResult.attackers.contains(troopInfo.getUserId())) {
                troops.add(troopInfo);
            }
        }
        for (ExpeditionWarTroop troopInfo : troops) {
            if (troopInfo.getSoldiers().isEmpty()) {
                ExpeditionTroopService.instance.safeRemove(troopInfo);
            } else if (battleResult.retreatUserIds.contains(troopInfo.getUserId())) {
                ExpeditionTroopService.instance.withdraw(troopInfo);
            } else {
                ExpeditionUserInfo troopUserInfo = ExpeditionService.instance.findExpeditionUser(troopInfo.getUserId());
                boolean isEnemyNode = ExpeditionBattleService.instance.isEnemy(troopUserInfo, mapNode);
                boolean isDefender = battleResult.defenders.contains(troopUserInfo.getId());
                boolean win = (isDefender && !battleResult.isAttackerWin) || (!isDefender && battleResult.isAttackerWin);
                try {
                    if (mapNode.isExpeditionBaseTower() || mapNode.isExpeditionBuffTower() || mapNode.isExpeditionMine() || mapNode.isExpeditionWatchTower()) {
                        if (!win) {
                            ExpeditionTroopService.instance.withdraw(troopInfo);
                        } else {
                            ExpeditionTroopService.instance.enterNode(troopInfo, mapNode);
                        }
                    } else {
                        if (isEnemyNode) {
                            ExpeditionTroopService.instance.withdraw(troopInfo);
                        } else {
                            ExpeditionTroopService.instance.enterNode(troopInfo, mapNode);
                        }
                    }
                } catch (Exception e) {
                    LoggerService.debug("troop {} user {} enter node {} failed after battle {}", troopInfo.getId(), troopInfo.getUserId(), mapNode.getId(), battle.getId());
                    ExpeditionTroopService.instance.withdraw(troopInfo);
                }
            }
        }
        if (battle.isQuickFight()) {
            ExpeditionBattleResultService.instance.sendQuickFightResult(battle.getFirstAttackerTroopId(), mapNode, battleResult.isAttackerWin);
        }
        ExpeditionBattleService.instance.startWaitingAttack(mapNode, battle.getId());
        return battleResult;
    }

    // boss现在正在节点上,并且当前的boss战是有效的
    public boolean hasValidBossAttacking(ExpeditionMapNode mapNode) {
        boolean ret = false;
        return ret;

    }

    public void checkBattleIsFailed(ExpeditionMapNode mapNode) {
        if (mapNode.isInBattle()) {
            ExpeditionBattle battle = WorldExpeditionBattleManager.getInstance(mapNode.getWarId()).getBattleRead(mapNode.getBattleId());
            if (battle == null || Time.nowLong() - battle.getFinishTime() > 60000 + battle.getCurrentJoinedTroopDataList().size() * 3000) {
                LoggerService.error("found failed battle , id {}, node {}", new Object[] { mapNode.getBattleId(), mapNode.getUserId() });
                failBattle(mapNode.getId(), mapNode.getWarId());
            }
        }
    }

    public void failBattle(long nodeId, long warId) {
        ExpeditionMapNode mapNode = ExpeditionMapNodeManager.getInstance(warId).getMapNodeWrite(nodeId);
        ExpeditionBattle battle = WorldExpeditionBattleManager.getInstance(mapNode.getWarId()).getBattleWrite(mapNode.getBattleId());
        if (battle != null) {
            battle.delete();
        }
        mapNode.setInBattle(false);
        mapNode.update();
        Map<Long, Long> troops = new HashMap<Long, Long>(mapNode.getMarchingTroops());
        for (long troopId : troops.keySet()) {
            ExpeditionWarTroop troopInfo = ExpeditionTroopService.instance.getTroopInfo(troopId);
            if (troopInfo != null) {
                try {
                	List<Integer> afterJoinItemGids = Lists.newArrayList();
            		for(Integer itemGid : troopInfo.getItemGids()) {
            			if(itemGid < 0) {
            				afterJoinItemGids.add(itemGid * -1);// failBattle道具要返还
            			}else {
            				afterJoinItemGids.add(itemGid);
            			}
            		}
            		troopInfo.setItemGids(afterJoinItemGids);
            		LoggerService.debug("fail Battle user:{},itemGids:{}",troopInfo.getUserId(),troopInfo.getItemGids());
                	ExpeditionTroopService.instance.update(troopInfo);
                	
                    ExpeditionTroopService.instance.withdraw(troopInfo);
                } catch (Exception e2) {
                    ExpeditionTroopService.instance.safeRemove(troopInfo);
                    LoggerService.error("withdraw failed after battle finished failed, troop id " + troopInfo.getId() + ", user " + troopInfo.getUserId(), e2);
                }
            } else {
                ExpeditionMapNodeTroopManager.removeMarchingTroop(nodeId, mapNode.getWarId(), troopId);
            }
        }
        troops = new HashMap<Long, Long>(mapNode.getDefendTroops());
        if(mapNode.isExpeditionMine()) {
        	for (long troopId : troops.keySet()) {
                ExpeditionWarTroop troopInfo = ExpeditionTroopService.instance.getTroopInfo(troopId);
                if (troopInfo != null) {
                	 try {
                         ExpeditionTroopService.instance.withdraw(troopInfo);
                     } catch (Exception e2) {
                         ExpeditionTroopService.instance.safeRemove(troopInfo);
                         LoggerService.error("mine node withdraw failed after battle finished failed, troop id " + troopInfo.getId() + ", user " + troopInfo.getUserId(), e2);
                     }
                } else {
                    ExpeditionMapNodeTroopManager.removeDefendingTroop(nodeId, mapNode.getWarId(), troopId);
                }
            }
        }else {
        	for (long troopId : troops.keySet()) {
                ExpeditionWarTroop troopInfo = ExpeditionTroopService.instance.getTroopInfo(troopId);
                if (troopInfo != null) {
                    try {
                        ExpeditionTroopService.instance.enterNode(troopInfo, mapNode);
                    } catch (Exception e2) {
                        ExpeditionTroopService.instance.safeRemove(troopInfo);
                        LoggerService.error("enter node failed after battle finished failed, troop id " + troopInfo.getId() + ", user " + troopInfo.getUserId(), e2);
                    }
                } else {
                    ExpeditionMapNodeTroopManager.removeDefendingTroop(nodeId, mapNode.getWarId(), troopId);
                }
            }
		}
        
    }

    public List<Integer> getFighterBattleInfoFromBattleResult(ExpeditionBattleResult result, long userId) {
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

    public List<Integer> getTitanSkinInfoFromBattleResult(ExpeditionBattleResult result, long userId) {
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

    public List<Integer> getTitanBattleInfoFromBattleResult(ExpeditionBattleResult result, long userId) {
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

    public List<Integer> getBattleTechsFromBattleResult(ExpeditionBattleResult result, long userId) {
        Map<Integer, Integer> battleTechMaps = Maps.newHashMap();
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
    
    private CityBattleRole getCityBattleRole(ExpeditionMapNode mapNode, long troopUserId) {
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

    
    public Map<Long, List<Integer>> getBattleItemGidsFromBattleResult(ExpeditionBattleResult result) {
    	Map<Long, List<Integer>> battleItemGids = Maps.newHashMap();
        if (result.battle != null && result.battle.getFinalBattleData() != null) {
            BattleData data = result.battle.getFinalBattleData();

            for (BattleTroopData t : data.marchingTroops) {
                if (t.userView != null && t.userView.expeditionItems != null && t.userView.expeditionItems.size() > 0) {
                	battleItemGids.put(t.userId, t.userView.expeditionItems);
                }
            }
            for (BattleTroopData t : data.enteringTroops) {
            	if (t.userView != null && t.userView.expeditionItems != null && t.userView.expeditionItems.size() > 0) {
            		battleItemGids.put(t.userId, t.userView.expeditionItems);
                }
            }
            for (BattleTroopData t : data.joinedTroopDataList) {
            	if (t.userView != null  && t.userView.expeditionItems != null && t.userView.expeditionItems.size() > 0) {
            		battleItemGids.put(t.userId, t.userView.expeditionItems);
                }
            }
        }
        return battleItemGids;
    }
    
    public Map<Long, List<Integer>> getBattleBuffsFromBattleResult(ExpeditionBattleResult result) {
    	Map<Long, List<Integer>> expeditionBattleBuffs = Maps.newHashMap();
        if (result.battle != null && result.battle.getFinalBattleData() != null) {
            BattleData data = result.battle.getFinalBattleData();

            for (BattleTroopData t : data.marchingTroops) {
                if (t.userView != null && t.userView.expeditionBattleBuffs != null && t.userView.expeditionBattleBuffs.size() > 0) {
                	expeditionBattleBuffs.put(t.userId, t.userView.expeditionBattleBuffs);
                }
            }
            for (BattleTroopData t : data.enteringTroops) {
            	if (t.userView != null && t.userView.expeditionBattleBuffs != null && t.userView.expeditionBattleBuffs.size() > 0) {
            		expeditionBattleBuffs.put(t.userId, t.userView.expeditionBattleBuffs);
                }
            }
            for (BattleTroopData t : data.joinedTroopDataList) {
            	if (t.userView != null  && t.userView.expeditionBattleBuffs != null && t.userView.expeditionBattleBuffs.size() > 0) {
            		expeditionBattleBuffs.put(t.userId, t.userView.expeditionBattleBuffs);
                }
            }
        }
        return expeditionBattleBuffs;
    }
}
