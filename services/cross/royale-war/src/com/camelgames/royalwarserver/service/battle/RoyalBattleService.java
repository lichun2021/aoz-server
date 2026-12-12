package com.camelgames.royalwarserver.service.battle;

import com.alibaba.fastjson.JSON;
import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.BattleSeedGenerator;
import com.camelgames.doomsdayserver.GameEnums.RoyalWarScoreType;
import com.camelgames.doomsdayserver.GameEnums.BattleFieldPosition;
import com.camelgames.doomsdayserver.GameEnums.BattleType;
import com.camelgames.doomsdayserver.GameEnums.CityBattleRole;
import com.camelgames.doomsdayserver.GameEnums.RoyalWarStatus;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.NpcConf;
import com.camelgames.doomsdayserver.configs.NpcConfManager;
import com.camelgames.doomsdayserver.configs.RoyalWarKillConfManager;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.lua.server.JavaBattleEngineWrapper;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleArmyData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleRetreatUser;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopWarriorData;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCBattleFight;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRetreatBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCWatchBattle;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWar;
import com.camelgames.doomsdayserver.rpc.impl.TestHandler;
import com.camelgames.doomsdayserver.service.battle.BattleEngineWrapper;
import com.camelgames.doomsdayserver.service.battle.NpcBattleResult;
import com.camelgames.doomsdayserver.service.battle.TroopFormation;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.royalwarserver.GameStorageManager;
import com.camelgames.royalwarserver.bean.RoyalUserInfo;
import com.camelgames.royalwarserver.bean.RoyalWarBuff;
import com.camelgames.royalwarserver.bean.RoyalWarTroop;
import com.camelgames.royalwarserver.rpc.RequestContext;
import com.camelgames.royalwarserver.schedule.RoyalBattleFightEvent;
import com.camelgames.royalwarserver.schedule.RoyalFinishBattleEvent;
import com.camelgames.royalwarserver.schedule.RoyalScheduleEventManager;
import com.camelgames.royalwarserver.service.LoggerService;
import com.camelgames.royalwarserver.service.RoyalBuffService;
import com.camelgames.royalwarserver.service.RoyalMailService;
import com.camelgames.royalwarserver.service.RoyalNpcService;
import com.camelgames.royalwarserver.service.RoyalOptimizeManager;
import com.camelgames.royalwarserver.service.RoyalRewardService;
import com.camelgames.royalwarserver.service.RoyalService;
import com.camelgames.royalwarserver.service.RoyalSystemConfigService;
import com.camelgames.royalwarserver.service.RoyalTroopService;
import com.camelgames.royalwarserver.service.RoyalViewService;
import com.camelgames.royalwarserver.world.RoyalActNode;
import com.camelgames.royalwarserver.world.RoyalBattle;
import com.camelgames.royalwarserver.world.RoyalMapNode;
import com.camelgames.royalwarserver.world.RoyalMapNodeManager;
import com.camelgames.royalwarserver.world.RoyalMapNodeTroopManager;
import com.camelgames.royalwarserver.world.RoyalMarchingTroop;
import com.camelgames.royalwarserver.world.RoyalMarchingTroopManager;
import com.camelgames.royalwarserver.world.WorldRoyalBattleManager;
import com.camelgames.royalwarserver.world.WorldRoyalMessageManager;
import com.camelgames.royalwarserver.world.WorldRoyalUser;
import com.camelgames.royalwarserver.world.WorldRoyalUserManager;
import com.camelgames.royalwarserver.world.WorldRoyalWar;
import com.camelgames.royalwarserver.world.WorldRoyalWarManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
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

public class RoyalBattleService {
    public static RoyalBattleService instance;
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

    public RoyalBattleService() {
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

    /**
     * 2.1 若对方已开启护罩且未发生战斗，则必须携带穿罩道具才能进入战斗		
	   2.2 若对方已开启护罩且正在发生战斗，不论是否携带穿罩道具都能进入战斗或排队（同基础底层规则）		
       2.3 若对方未开启护罩，则正常进入战斗		

     * @param troopInfo
     * @param mapNode
     */
    public void joinBattle(RoyalWarTroop troopInfo, RoyalMapNode mapNode) {
//    	if(troopInfo.getItemGids() != null && troopInfo.getItemGids().size() > 0) {
//    		List<Integer> afterJoinItemGids = Lists.newArrayList();
//    		for(Integer itemGid : troopInfo.getItemGids()) {
//    			if(itemGid == GlobalType.itemRW2.id()) {//穿透护罩判断当前进入时刻protect状态再处理是否返还
//            		if(mapNode.hasProtect()) {
//            			afterJoinItemGids.add(itemGid * -1);
//            		}else {
//            			afterJoinItemGids.add(itemGid);
//					}
//            	}else {
//            		afterJoinItemGids.add(itemGid * -1);//暂时乘以-1 具体到战斗中再判断是否发生大规模战斗
//            	}
//    		}
//    		troopInfo.setItemGids(afterJoinItemGids);
//        	RoyalTroopService.instance.update(troopInfo);
//        }
    	
        List<RoyalWarTroop> troops = new ArrayList<RoyalWarTroop>();
        troops.add(troopInfo);

        joinBattle(troops, mapNode, null);
    }

    public void joinBattle(List<RoyalWarTroop> troopInfos, RoyalMapNode mapNode, List<Long> watingAttackRemovedTroopIds) {
        RoyalBattle battle = WorldRoyalBattleManager.getInstance(mapNode.getWarId(),mapNode.getBattleField()).getBattleWrite(mapNode.getBattleId(),mapNode.getBattleField());
        boolean needFight = false;
        for (RoyalWarTroop troopInfo : troopInfos) {
            if (battle.getCurrentJoinedTroopIds().contains(troopInfo.getId())) {
                LoggerService.debug("ignore joined troop in joinBattle {} user {} node {}", troopInfo.getId(), troopInfo.getUserId(), mapNode.getId());
                continue;
            }
            needFight = true;
            if (battle.getCurrentJoinedTroopIds().isEmpty() && troopInfo.getEndMarchTime() > battle.getStartTime()) { // 修正到达时间有误差导致快速战斗无法获取进攻方部队的问题
                LoggerService.info("troop {} end march time < battle start time", troopInfo.getId());
                troopInfo.setEndMarchTime(battle.getStartTime());
                RoyalTroopService.instance.update(troopInfo);
            }
            RoyalMapNodeTroopManager.removeWaitingAttackTroop(mapNode.getId(), mapNode.getWarId(), mapNode.getBattleField(),troopInfo.getId(),watingAttackRemovedTroopIds);
            if (RoyalBattleService.instance.isEnemy(troopInfo, mapNode)) {
                if (battle.getFirstAttackerId() == UserInfo.NO_USER) {
                    battle.setFirstAttackerId(troopInfo.getUserId());
                    battle.setFirstAttackerTroopId(troopInfo.getId());
                    
                    long lastPathNode = troopInfo.getFromNodeId();
                    battle.setFirstAttackerPosX(RoyalMapNode.idToX(lastPathNode));
                    battle.setFirstAttackerPosY(RoyalMapNode.idToY(lastPathNode));
                    if (troopInfo.isRallyTroop()) {
                        battle.setType(BattleType.rally);
                    } else {
                        if (mapNode.isRoyalMonster()) {
                            battle.setType(BattleType.RoyalMonster);
                        }
                    }

                } else if (isEnemy(troopInfo.getUserId(), battle.getFirstAttackerId(),troopInfo.getWarId())) {
                    throw RPCExceptions.unknow();
                }
                
                if(troopInfo.getItemGids() != null && troopInfo.getItemGids().size() > 0) {
            		List<Integer> afterJoinItemGids = Lists.newArrayList();
            		for(Integer itemGid : troopInfo.getItemGids()) {
            			if(itemGid == GlobalType.itemRW2.id()) {//穿透护罩判断当前进入时刻protect状态再处理是否返还
                    		if(mapNode.hasProtect()) {
                    			afterJoinItemGids.add(itemGid * -1);
                    		}else {
                    			afterJoinItemGids.add(itemGid);
        					}
                    	}else {
                    		afterJoinItemGids.add(itemGid * -1);//暂时乘以-1 具体到战斗中再判断是否发生大规模战斗
                    	}
            		}
            		troopInfo.setItemGids(afterJoinItemGids);
            		LoggerService.debug("joinBattle user:{},itemGids:{}",troopInfo.getUserId(),troopInfo.getItemGids());
                	RoyalTroopService.instance.update(troopInfo);
                }
            }
        }
        if (needFight) {
            battle.update();
            fight(battle, watingAttackRemovedTroopIds);
        }
    }

    public void waitBattle(RoyalWarTroop troopInfo, long battleId, String invokeName) {
        waitBattle(Lists.newArrayList(troopInfo), battleId, invokeName);
    }

    public void waitBattle(List<RoyalWarTroop> troopInfos, long battleId, String invokeName) {
        for (RoyalWarTroop troopInfo : troopInfos) {
            RoyalTroopService.instance.setTroopStatus(troopInfo, TroopStatus.waitingAttack);
            RoyalTroopService.instance.addWaitingAttackTroopInNode(troopInfo, battleId, invokeName);
        }
    }

    public RPCWatchBattle.Response watchBattle(long watcherUserId, RoyalMapNode cityNode) {
        RoyalBattle battle = WorldRoyalBattleManager.getInstance(cityNode.getWarId(),cityNode.getBattleField()).getBattleRead(cityNode.getBattleId(),cityNode.getBattleField());
        if (battle == null) {
            cityNode = RoyalMapNodeManager.getInstance(cityNode.getWarId(),cityNode.getBattleField()).getMapNodeWrite(cityNode.getId());
            cityNode.setInBattle(false);
            cityNode.update();
            return null;
        } else {
            WorldRoyalBattleManager.getInstance(cityNode.getWarId(),cityNode.getBattleField()).addWatcher(cityNode.getBattleId(), watcherUserId);
            WorldRoyalUser user = WorldRoyalUserManager.getInstance().getUserWrite(watcherUserId);
            user.addWatchBattleId(battle.getId());
            user.update();

            RPCWatchBattle.Response ret = WorldRoyalBattleManager.getInstance(cityNode.getWarId(),cityNode.getBattleField()).getWatchBattleCache(battle.getId());
            if (ret == null || Time.nowInt() - ret.createTime > 2) {
                ret = new RPCWatchBattle.Response();
                ret.battleData = battle.getCurrentBattleData().copy();
                if (!RoyalSystemConfigService.instance.isWatchBattleOptimize()) {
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

                ret.x = RoyalMapNode.idToX(cityNode.getId());
                ret.y = RoyalMapNode.idToY(cityNode.getId());
                ret.createTime = Time.nowInt();
                
                ret.battleData.marchingTroops = allTroopData;
                
                RoyalViewService.instance.fillResponseMessage(ret);
                WorldRoyalBattleManager.getInstance(cityNode.getWarId(),cityNode.getBattleField()).setWatchBattleCache(battle.getId(), ret);
                LoggerService.debug("set watchbattle cache {} {}", battle.getId(), watcherUserId);
            } else {
                LoggerService.debug("reuse watchbattle cache {} {}", battle.getId(), watcherUserId);
            }

            WorldRoyalMessageManager.instance.sendToUser(watcherUserId, ret);
            return ret;
        }
    }

    public RoyalBattle startBattle(RoyalMapNode mapNode) {
        mapNode = RoyalMapNodeManager.getInstance(mapNode.getWarId(),mapNode.getBattleField()).getMapNodeWrite(mapNode.getId());
        long startTime = Time.nowLong();
        RoyalWar war = RoyalService.instance.findRoyalWar(mapNode.getWarId());
        RoyalBattle battle = mapNode.createBattle();
        battle.setRoyaleWarStatus(war.getStatus());
        battle.setStartTime(startTime);
        battle.setInitRandomSeed((int) (startTime % (30 * 24 * 3600) + battle.hashCode()));
        battle.setBattleSeed(BattleSeedGenerator.createRandomSeed());
        battle.setCurrentBattleData(this.createInitBattleData(mapNode, battle));
        battle.setFirstDefenderId(mapNode.getUserId());
        battle.create();
        mapNode.setInBattle(true);
        mapNode.update();

        if (mapNode.isCity()) {
            RoyalTroopService.instance.createCityDefenceTroop(mapNode);
        }
        for (RoyalWarTroop troopInfo : RoyalTroopService.instance.getDefendTroopList(mapNode.getId(), mapNode.getWarId(),mapNode.getBattleField())) {
            RoyalTroopService.instance.setTroopStatus(troopInfo, TroopStatus.battle);
        }
        LoggerService.debug("battle {} started", battle.getId());
        return battle;
    }

    public Map<Long, ViewUserSimple> getBattleUserList(List<BattleTroopData> armies, RoyalBattle battle, RoyalMapNode node) {
        Map<Long, ViewUserSimple> ret = new HashMap<Long, ViewUserSimple>();
        for (BattleTroopData army : armies) {
            long userId = army.userId;
            ViewUserSimple view = null;
            if (RoyalSystemConfigService.instance.isWatchBattleOptimize() && army.userView != null) {
                //这个函数只在watchBattle的时候调用，并不需要实时去刷新相关的玩家数据，在army中包含的是服务器上一次fight的缓存，理论上应该够用了
                view = army.userView;
            } else {
                RoyalWarTroop troopInfo = RoyalTroopService.instance.getTroopInfo(army.troopId);
                if (troopInfo == null) {
                    LoggerService.debug("getBattleUserList troopinfo is null userId:{} ,troopId:{}", userId, army.troopId);
                    continue;
                }

                if (userId == UserInfo.NPC_USER) {
                    if (battle.isRoyalMonster() ) {
                        view = army.userView;
                    } else {
                        view = RoyalViewService.instance.createNpcView(userId);
                        view.x = RoyalMapNode.idToX(troopInfo.getFromNodeId());
                        view.y = RoyalMapNode.idToY(troopInfo.getFromNodeId());
                        view.armySourceId = army.armySourceId;
                        view.name = army.userView.name;
                    }
                } else {
                    CityBattleRole role = getCityBattleRole(node, troopInfo.getUserId());
                    view = RoyalViewService.instance.createBattleUserView(userId, role, troopInfo.getFighterId(), troopInfo.getItemGids());
                }
            }
            ret.put(army.userId, view);
        }
        return ret;
    }

    private List<BattleTroopData> getArmyDataList(RoyalMapNode mapNode, List<Long> watingAttackRemovedTroopIds) {
        RoyalBattle battle = WorldRoyalBattleManager.getInstance(mapNode.getWarId(),mapNode.getBattleField()).getBattleRead(mapNode.getBattleId(),mapNode.getBattleField());

        List<BattleTroopData> ret = new ArrayList<BattleTroopData>();
        List<RoyalWarTroop> troopInfos = new ArrayList<RoyalWarTroop>();
        for (RoyalWarTroop troopInfo : RoyalTroopService.instance.getDefendTroopList(mapNode.getId(), mapNode.getWarId(),mapNode.getBattleField())) {
            if (!battle.getCurrentJoinedTroopIds().contains(troopInfo.getId())) {
                troopInfos.add(troopInfo);
            }
        }
        GameUtility.randomSort(troopInfos);
        LoggerService.debug("get army list, node {}, marching troop {}", new Object[] { mapNode.getId(), JsonUtils.toString(mapNode.getMarchingTroops()) });
        
        
        List<RoyalWarTroop> marchingTroopsA = Lists.newArrayList(); // 已经从watingAttack中移出的marchingTroopsA
        List<RoyalWarTroop> marchingTroopsB = Lists.newArrayList(); // 未从watingAttack中移出的marchingTroopsB
        for (long troopId : mapNode.getMarchingTroops().keySet()) {
            RoyalWarTroop troopInfo = RoyalTroopService.instance.getTroopInfo(troopId);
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
        Collections.sort(marchingTroopsA, new Comparator<RoyalWarTroop>() {
            @Override
            public int compare(RoyalWarTroop o1, RoyalWarTroop o2) {
                return Long.compare(o1.getEndMarchTime(), o2.getEndMarchTime());
            }
        });
        Collections.sort(marchingTroopsB, new Comparator<RoyalWarTroop>() {
            @Override
            public int compare(RoyalWarTroop o1, RoyalWarTroop o2) {
                return Long.compare(o1.getEndMarchTime(), o2.getEndMarchTime());
            }
        });
        List<RoyalWarTroop> marchingTroops = new ArrayList<RoyalWarTroop>();
        marchingTroops.addAll(marchingTroopsA);
        marchingTroops.addAll(marchingTroopsB);
        
        for (RoyalWarTroop troopInfo : marchingTroops) {
            if (troopInfo.getId() != battle.getFirstAttackerTroopId()) {
                continue;
            }
            if (!battle.getCurrentJoinedTroopIds().contains(troopInfo.getId())) {
                troopInfos.add(troopInfo);
//                if (troopInfo.isRallyLeader()) {
//                    troopInfos.addAll(RoyalRallyService.instance.getPartnerTroops(troopInfo));
//                }
            }
        }

        for (RoyalWarTroop troopInfo : marchingTroops) {
            if (troopInfo.getId() == battle.getFirstAttackerTroopId()) {
                continue;
            }
            boolean canJoin = false;

            if (!battle.getCurrentJoinedTroopIds().contains(troopInfo.getId())) {
                if (troopInfo.getUserId() == mapNode.getUserId() && mapNode.isCity()) {
                    canJoin = true;
                } else {
                    boolean joined = false;
                    for (RoyalWarTroop joinedTroop : troopInfos) {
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
                    if (!isEnemy(troopInfo.getUserId(), battle.getFirstAttackerId(),troopInfo.getWarId())) {
                        canJoin = !joined && !battle.isRallyBattle() && !troopInfo.isRallyTroop();
                    }
                }
            }
            if (canJoin) {
                troopInfos.add(troopInfo);
//                if (troopInfo.isRallyLeader()) {
//                    troopInfos.addAll(RoyalRallyService.instance.getPartnerTroops(troopInfo));
//                }
            }
        }

        for (RoyalWarTroop troopInfo : troopInfos) {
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

        if (mapNode.isRoyalMonster()) {
            if (!battle.getCurrentJoinedTroopIds().contains(RoyalWarTroop.NPC_TROOP_ID)) {
                ret.addAll(RoyalNpcService.instance.getActivityMonsterTroopDataByNode(mapNode));
            }
        }
        return ret;
    }

    public BattleTroopData buildBattleTroopDataInSpeedUp(RoyalBattle battle, RoyalWarTroop troopInfo) {
        int arrivedFrame = (int) Math.max(0, ((troopInfo.getEndMarchTime() - battle.getStartTime()) / ConstantConfig.battle_frame_time));
        BattleTroopData troopData = new BattleTroopData();
        troopData.arriveFrame = arrivedFrame;
        troopData.troopId = troopInfo.getId();
        troopData.speedupData = true;
        troopData.userId = troopInfo.getUserId();

        return troopData;
    }

    public BattleTroopData buildBattleTroopData(RoyalBattle battle, RoyalMapNode mapNode, RoyalWarTroop troopInfo) {
        int armyId = getArmyId(battle.getCurrentBattleData(), troopInfo);
        long arrivedTime = troopInfo.getEndMarchTime();
        int arrivedFrame = (int) Math.max(0, ((troopInfo.getEndMarchTime() - battle.getStartTime()) / ConstantConfig.battle_frame_time));
        TroopFormation formation = new TroopFormation(troopInfo.getUserId(), troopInfo.getSoldiers(), troopInfo.isRallyTroop());
        WorldRoyalUser user = WorldRoyalUserManager.getInstance().getUserRead(troopInfo.getUserId());
        long armySourceId = user.getBattleArmySourceId(mapNode.getWarId());
        BattleTroopData troopData = new BattleTroopData();
        troopData.troopId = troopInfo.getId();
        troopData.userId = troopInfo.getUserId();
        CityBattleRole role = getCityBattleRole(mapNode, troopInfo.getUserId());
        if(role == CityBattleRole.attacker) {
        	troopData.userView = RoyalViewService.instance.createBattleUserView(troopInfo.getUserId(),role, troopInfo.getFighterId(), troopInfo.getItemGids());
        }else {
            List<Integer> defenderItemGids = Lists.newArrayList();
            if (mapNode.getUserId() == troopInfo.getUserId() && troopInfo.getSoldierPop() > 0) {
                WorldRoyalWar war = WorldRoyalWarManager.getInstance().getWarRead(troopInfo.getWarId());
                RoyalWarBuff warBuff = RoyalBuffService.instance.findBuff(war.getId(), mapNode.getUserId(), GlobalType.itemRW3.id(), 0);
                if(warBuff != null && warBuff.isTakeEffect()) {
                    defenderItemGids.add(GlobalType.itemRW3.id());
                    LoggerService.debug("buildBattleTroopData defendNodeUser:{} defenderItemGids :{}",mapNode.getUserId(),defenderItemGids);
                }
            }
        	troopData.userView = RoyalViewService.instance.createBattleUserView(troopInfo.getUserId(),role, troopInfo.getFighterId(), defenderItemGids);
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

    public void fight(RoyalBattle battle, List<Long> watingAttackRemovedTroopIds) {
        battle = WorldRoyalBattleManager.getInstance(battle.getWarId(),battle.getBattleField()).getBattleWrite(battle.getId(),battle.getBattleField());
        RoyalMapNodeManager royalMapNodeManager = RoyalMapNodeManager.getInstance(battle.getWarId(),battle.getBattleField());
        Assertion.notNull(royalMapNodeManager, "fight royalMapNodeManager is null battleId %d,warID %d battleField %d", battle.getId() , battle.getWarId(),battle.getBattleField());
        RoyalMapNode mapNode = royalMapNodeManager.getMapNodeWrite(battle.getNodeId());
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
        BattleData battleData = RoyalBattleService.instance.createInitBattleData(mapNode, battle);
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
        for (RoyalWarTroop joinedTroop : getBattleJoinedTroopList(battle.getCurrentBattleData())) {
            if (joinedTroop.getStatus() != TroopStatus.battle) {
                RoyalTroopService.instance.setTroopStatus(joinedTroop, TroopStatus.battle);
            }
            joinedTroop.setEndBattleTime(battle.getFinishTime());
            RoyalTroopService.instance.update(joinedTroop);
        }
        // bug 集结部队到达目标节点后开始战斗,参与集结的部队显示倒计时为00:00
//        for (RoyalWarTroop joinedTroop : getBattleJoinedTroopList(battle.getCurrentBattleData())) {
//            if (joinedTroop.isRallyLeader()) {
//                for (RoyalWarTroop partnerTroop : RoyalRallyService.instance.getPartnerTroops(joinedTroop)) {
//                    RoyalCommonResponse.addUpdateView(partnerTroop.getUserId(), RoyalViewService.instance.createRallyTroopView(joinedTroop));
//                }
//            }
//        }
        RoyalFinishBattleEvent event = null;
        if (quickFight) {
            event = new RoyalFinishBattleEvent(battle, 0);
        } else {
            event = new RoyalFinishBattleEvent(battle);
        }
        RoyalScheduleEventManager.instance.submit(event);

    }

    public List<RoyalWarTroop> getBattleJoinedTroopList(BattleData battleData) {
        List<RoyalWarTroop> ret = new ArrayList<RoyalWarTroop>();
        for (BattleTroopData troopData : battleData.joinedTroopDataList) {
            if (troopData.troopId == RoyalWarTroop.NPC_TROOP_ID) {
                continue;
            }
            RoyalWarTroop joinedTroop = RoyalTroopService.instance.getTroopInfo(troopData.troopId);
            if (joinedTroop == null) {
                LoggerService.debug("fight error troopId:{} is null, battleId:{}", troopData.troopId, battleData.id);
            } else {
                ret.add(joinedTroop);
            }
        }
        return ret;
    }

    private boolean checkQuickFight(RoyalBattle battle, List<BattleTroopData> troopDataList) {
        long mapNodeId = battle.getNodeId();
        RoyalMapNode mapNode = RoyalMapNodeManager.getInstance(battle.getWarId(),battle.getBattleField()).getMapNodeRead(mapNodeId);
        long attackerPower = 0;
        long defencerPower = 0;
        for (BattleTroopData troopData : troopDataList) {
            if ((troopData.userId == UserInfo.NPC_USER && battle.isRoyalMonster()) || (troopData.userId == UserInfo.NPC_USER && battle.isWaterMonster())) {
                Map<Integer, Double> npcWarriorMap = new HashMap<Integer, Double>();
                for (BattleTroopWarriorData d : troopData.warriors) {
                    npcWarriorMap.putAll(d.soldiers);
                }
                defencerPower += WarriorConfManager.getInstance().getWarriorPowerDouble(npcWarriorMap);
            } else {
                RoyalWarTroop troopInfo = RoyalTroopService.instance.getTroopInfo(troopData.troopId);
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

    private int getArmyId(BattleData initBattleData, RoyalWarTroop troopInfo) {
        RoyalUserInfo user = RoyalService.instance.findRoyalUser(troopInfo.getUserId());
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
            boolean javaBattleEngine = RoyalSystemConfigService.instance.isOpenJavaBattleEngine();
            RPCBattleFight.Response response = javaBattleEngine
                    ? JavaBattleEngineWrapper.processFightRequest(request) : engineWrapper.processFightRequest(request);
            LoggerService.debug("fight request duration: " + (Time.nowLong() - time));

            if (RoyalSystemConfigService.instance.enableDebugBattleEngineTest()) {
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

    public BattleData createInitBattleData(RoyalMapNode mapNode, RoyalBattle battle) {
        BattleData data = new BattleData();
        data.snapData.timeNotCounted = 0;
        data.snapData.itemId = 0;
        data.snapData.frameCount = 0;
        data.snapData.startTime = battle.getStartTime();
        data.snapData.randomSeed = battle.getBattleSeed();
        data.id = battle.getId();
        data.maxWarriorInBattle = ConstantConfig.max_warrior_in_battle;
        data.disableTech = false;//mapNode.isNpc1();
        return data;
    }

    public BattleReport getBattleReport(long id) {
        long realId = id / 10000;
        int serverId = (int) (id % 10000);
        JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
        return dbTool.get(BattleReport.class, realId);
    }

    public void removeMarchingArmyToBattle(RoyalMapNode node, RoyalMarchingTroop marchingTroop) {
        RoyalWarTroop troopInfo = RoyalTroopService.instance.getTroopInfo(marchingTroop.getId());
        if (troopInfo.getStatus() == TroopStatus.battle) {
            throw RPCExceptions.unknow();
        }

        RoyalBattle battle = WorldRoyalBattleManager.getInstance(node.getWarId(),node.getBattleField()).getBattleRead(node.getBattleId(),node.getBattleField());
        if (battle.getWatcherIds().size() > 0) {
            RoyalBattleService.instance.deleteMarchingArmyToBattleWatcher(node, marchingTroop.getId());
        }

        if (battle.willJoin(marchingTroop.getId())) {
            RoyalScheduleEventManager.instance.submit(new RoyalBattleFightEvent(battle.getId(), 0));
        }
        WorldRoyalBattleManager.getInstance(node.getWarId(),node.getBattleField()).setWatchBattleCache(battle.getId(), null);
    }

    public void addMarchingArmyToBattleWatcher(RoyalMapNode toNode, long troopId, boolean fullData) {
        RoyalBattle battle = WorldRoyalBattleManager.getInstance(toNode.getWarId(),toNode.getBattleField()).getBattleRead(toNode.getBattleId(),toNode.getBattleField());
        RoyalMarchingTroop troop = RoyalMarchingTroopManager.getInstance(toNode.getWarId(),toNode.getBattleField()).getTroopRead(troopId);
        if (battle.getWatcherIds().size() > 0 && battle.getFinishTime() > troop.getEndMarchTime()) {
            RoyalWarTroop troopInfo = RoyalTroopService.instance.getTroopInfo(troop.getId());
            BattleTroopData armyData = null;
            if (fullData) {
                armyData = this.buildBattleTroopData(battle, toNode, troopInfo);
            } else {
                armyData = this.buildBattleTroopDataInSpeedUp(battle, troopInfo);
            }
            RoyalOptimizeManager.sendAddMarchingTroopMessage(battle, armyData, toNode);
        }
        WorldRoyalBattleManager.getInstance(toNode.getWarId(),toNode.getBattleField()).setWatchBattleCache(battle.getId(), null);
    }

    public void deleteMarchingArmyToBattleWatcher(RoyalMapNode toNode, long troopId) {
        RoyalBattle battle = WorldRoyalBattleManager.getInstance(toNode.getWarId(),toNode.getBattleField()).getBattleRead(toNode.getBattleId(),toNode.getBattleField());
        RoyalMarchingTroop troop = RoyalMarchingTroopManager.getInstance(toNode.getWarId(),toNode.getBattleField()).getTroopRead(troopId);
        if (battle.getWatcherIds().size() > 0 && battle.getFinishTime() > troop.getEndMarchTime()) {
            RoyalOptimizeManager.sendDeleteMarchingTroop(battle.getWatcherIds(), troop.getId(), battle.getId());
        }
        WorldRoyalBattleManager.getInstance(toNode.getWarId(),toNode.getBattleField()).setWatchBattleCache(battle.getId(), null);
    }

    public boolean isEnemy(long user1Id, long user2Id, long warId) {
        if (user1Id == user2Id) {
            return false;
        }

        if (user1Id == UserInfo.NPC_USER || user2Id == UserInfo.NPC_USER) {
            return true;
        }
        if (user1Id == UserInfo.NO_USER || user2Id == UserInfo.NO_USER) {
            return false;
        }

        WorldRoyalWar worldRoyalWar = WorldRoyalWarManager.getInstance().getWarRead(warId);
        if (worldRoyalWar != null && worldRoyalWar.inS3()) {
            return true;
        }

        WorldRoyalUser user1 = WorldRoyalUserManager.getInstance().getUserRead(user1Id);
        WorldRoyalUser user2 = WorldRoyalUserManager.getInstance().getUserRead(user2Id);
        return !user1.hasAlliance() || !user2.hasAlliance() || user1.getAllianceId() != user2.getAllianceId();
    }

    public boolean isEnemy(RoyalUserInfo user, RoyalMapNode node) {
        return isEnemy(user.getId(), node);
    }

    public boolean isEnemy(long userId, RoyalMapNode node) {
        if (userId == UserInfo.NPC_USER) {
            if (node.isRoyalMonster()) {
                return false;
            } else {
                return true;
            }
        }
        if (userId == UserInfo.NO_USER) {
            return false;
        }
        WorldRoyalUser user = WorldRoyalUserManager.getInstance().getUserRead(userId);
        if (user == null) {
            return false;
        }
        return isEnemy(userId, node.getUserId(), node.getWarId());
    }

    public boolean isEnemy(RoyalWarTroop troopInfo, RoyalMapNode mapNode) {
        long userId = troopInfo.getUserId();
        if (userId == UserInfo.NPC_USER) {
            return isEnemy(userId, mapNode);
        } else {
            return isEnemy(troopInfo.getUserId(), mapNode);
        }
    }

    public boolean isEnemy(RoyalWarTroop troopInfo1, RoyalWarTroop troopInfo2) {
        return isEnemy(troopInfo1.getUserId(), troopInfo2.getUserId(), troopInfo1.getWarId());
    }

    public RPCRetreatBattle.Response startRetreatBattle(RoyalBattle battle, RoyalMapNode mapNode, long userId) {
        battle = WorldRoyalBattleManager.getInstance(battle.getWarId(),battle.getBattleField()).getBattleWrite(battle.getId(),battle.getBattleField());
        for (BattleRetreatUser quitingUser : battle.getRetreatUsers()) {
            if (quitingUser.userId == userId) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }
        }
        
     // 客户端在等待队列中使用战场撤军bug,导致战斗引擎报错bug
        boolean inBattle = false;
        if (battle.getCurrentBattleData().joinedTroopDataList != null) {
            for (BattleTroopData td : battle.getCurrentBattleData().joinedTroopDataList) {
                if (td.userId == userId) {
                    inBattle = true;
                    break;
                }
            }
        }
        Assertion.isTrue(inBattle, RPCErrorType.ErrorDataError, "user {} must in battle, retreat battle", userId);
        
        WorldRoyalUser user = WorldRoyalUserManager.getInstance().getUserRead(userId);
        BattleRetreatUser retreatUser = new BattleRetreatUser();
        retreatUser.time = Time.nowLong() + ConstantConfig.battle_retreat_time * Time.Second;
        retreatUser.frame = (int) ((retreatUser.time - battle.getStartTime()) / ConstantConfig.battle_frame_time);
        retreatUser.userId = userId;
        retreatUser.armySourceId = user.getBattleArmySourceId(battle.getWarId());
        battle.addRetreatUser(retreatUser);
        battle.update();
        RoyalScheduleEventManager.instance.submit(new RoyalBattleFightEvent(battle.getId(), retreatUser.time));
        List<Long> watchers = new ArrayList<Long>(battle.getWatcherIds());
        watchers.remove(userId);
        RoyalOptimizeManager.sendRetreatBattleMessage(watchers, retreatUser, mapNode);
        RPCRetreatBattle.Response response = RoyalViewService.instance.createRetreatBattleMessage(retreatUser, mapNode);
        return response;
    }

    public void unwatchBattle(long userId, long battleId) {
        WorldRoyalUser user = WorldRoyalUserManager.getInstance().getUserWrite(userId);
        WorldRoyalBattleManager.getInstance(RoyalMapNode.getWarIdByBattleId(battleId),RoyalMapNode.getBattleFieldByBattleId(battleId)).removeWatcher(battleId, userId);
        user.removeWatchBattleId(battleId);
        user.update();
    }

    public void unwatchAllBattle(long userId) {
        WorldRoyalUser user = WorldRoyalUserManager.getInstance().getUserWrite(userId);
        List<Long> battleIds = Lists.newArrayList(user.getWatchBattleIds());
        for (long battleId : battleIds) {
            unwatchBattle(userId, battleId);
        }
    }

    public boolean hasAttacking(RoyalMapNode node) {
        if (!node.getRallyingTroops().isEmpty()) {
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

    private boolean hasUserTroop(List<RoyalWarTroop> troops, long userId) {
        for (RoyalWarTroop troop : troops) {
            if (troop.getUserId() == userId) {
                return true;
            }
        }
        return false;
    }
    
    public void startWaitingAttack(RoyalMapNode mapNode) {
        startWaitingAttack(mapNode, null);
    }

    public void startWaitingAttack(RoyalMapNode mapNode, Long battleId) {
    	 if (battleId != null) {
             LoggerService.debug("battleId {} loopIdx waitingAttackTroops {}", battleId, JSON.toJSONString(mapNode.getWaitingAttackTroops()));
         }
         List<Long> watingAttackRemovedTroopIds = Lists.newArrayList();
    	
        while (!mapNode.getWaitingAttackTroops().isEmpty()) {
            long firstTroopId = mapNode.getWaitingAttackTroops().keySet().iterator().next();
            RoyalWarTroop firstTroopInfo = RoyalTroopService.instance.getTroopInfo(firstTroopId);
            if (isEnemy(firstTroopInfo, mapNode)) {
                boolean isRallyAttack = firstTroopInfo.isRallyTroop();
                List<RoyalWarTroop> attackTroops = new ArrayList<RoyalWarTroop>();
                attackTroops.add(firstTroopInfo);
                for (long troopId : mapNode.getWaitingAttackTroops().keySet()) {
                    RoyalWarTroop troopInfo = RoyalTroopService.instance.getTroopInfo(troopId);
                    if (!isEnemy(troopInfo, firstTroopInfo) && !hasUserTroop(attackTroops, troopInfo.getUserId())) {
                        if (!isRallyAttack && !troopInfo.isRallyTroop()) {
                            attackTroops.add(troopInfo);
                        }
                    }
                }
                RoyalBattleService.instance.startBattle(mapNode);
                RoyalBattleService.instance.joinBattle(attackTroops, mapNode, watingAttackRemovedTroopIds);
                break;
            } else {
            	 try {
                     RoyalTroopService.instance.enterNode(firstTroopInfo, mapNode);
                 } catch (Exception e) {
                     LoggerService.debug("troop {} user {} enter node {} failed after battle in startWaitingAttack", firstTroopInfo.getId(), firstTroopInfo.getUserId(), mapNode.getId());
                     RoyalTroopService.instance.withdraw(firstTroopInfo);
                 }
            }
        }
    }

    public boolean needWaitBattle(RoyalWarTroop troopInfo, RoyalMapNode mapNode) {
        if (mapNode.isInBattle()) {
            RoyalBattle battle = WorldRoyalBattleManager.getInstance(troopInfo.getWarId(),troopInfo.getBattleField()).getBattleRead(mapNode.getBattleId(),mapNode.getBattleField());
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
                    if (troopData.troopId == RoyalWarTroop.NPC_TROOP_ID && mapNode.isRoyalMonster()) {
                        continue;
                    }
                    RoyalWarTroop joinedTroop = RoyalTroopService.instance.getTroopInfo(troopData.troopId);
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
                if (!isEnemy(troopInfo.getUserId(), battle.getFirstAttackerId(),mapNode.getWarId())) {
                	WorldRoyalWar worldRoyalWar = WorldRoyalWarManager.getInstance().getWarRead(mapNode.getWarId());
                    canJoin = !joined && !battle.isRallyBattle() && !troopInfo.isRallyTroop() && !worldRoyalWar.inS3();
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

    public boolean isAttacking(RoyalWarTroop troopInfo) {
        RoyalMapNode mapNode = RoyalMapNodeManager.getInstance(troopInfo.getWarId(),troopInfo.getBattleField()).getMapNodeRead(troopInfo.getToNodeId());
        return (isEnemy(troopInfo, mapNode) ) ;
    }

    public void addBattleTechEffectValue(RoyalUserInfo userInfo, Map<Integer, Integer> techEffects, TechEffectType type) {
        Integer value = RoyalService.instance.getUserEffectValue(userInfo.getId(), type);
        GameUtility.add(techEffects, type.id(), value);
    }

    public List<Integer> getBattleEffects(long userId) {
        RoyalUserInfo userInfo = RoyalService.instance.findRoyalUser(userId);
        Map<Integer, Integer> effects = new HashMap<Integer, Integer>();

        for (TechEffectType type : TechEffectType.titanSpecialEffectTypes) {
            addBattleTechEffectValue(userInfo, effects, type);
        }
        
        for (TechEffectType type : TechEffectType.battleEffectTypes) {
            addBattleTechEffectValue(userInfo, effects, type);
        }
        int attValue = RoyalService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.battleAtt);
        for (TechEffectType type : TechEffectType.attTypes) {
            GameUtility.add(effects, type.id(), attValue);
        }
        int defValue = RoyalService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.battleDef);
        for (TechEffectType type : TechEffectType.defTypes) {
            GameUtility.add(effects, type.id(), defValue);
        }
        int hpValue = RoyalService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.battleHp);
        for (TechEffectType type : TechEffectType.hpTypes) {
            GameUtility.add(effects, type.id(), hpValue);
        }
        
        int titanAttValue = RoyalService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.TitanAllAttack);
        for (TechEffectType type : TechEffectType.titanAttTypes) {
            GameUtility.add(effects, type.id(), titanAttValue);
        }
        int titanDefValue = RoyalService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.TitanAllDefend);
        for (TechEffectType type : TechEffectType.titanDefTypes) {
            GameUtility.add(effects, type.id(), titanDefValue);
        }
        int titanHpValue = RoyalService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.TitanAllHp);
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
        RoyalUserInfo userInfo = RoyalService.instance.findRoyalUser(userId);
        List<Integer> list = this.getBattleEffects(userId);

        Map<Integer, Integer> effects = GameUtility.convertIntListToMap(list);
        int hpValue = RoyalService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.battleAttackerHp);
        if (hpValue != 0) {
            for (TechEffectType type : TechEffectType.hpTypes) {
                GameUtility.add(effects, type.id(), hpValue);
            }
        }
        
        int attValue = RoyalService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.battleAttackerAtt);
        if (attValue != 0) {
            for (TechEffectType type : TechEffectType.attTypes) {
                GameUtility.add(effects, type.id(), attValue);
            }
        }

        int defValue = RoyalService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.battleAttackerDef);
        if (defValue != 0) {
            for (TechEffectType type : TechEffectType.defTypes) {
                GameUtility.add(effects, type.id(), attValue);
            }
        }
        
        return GameUtility.convertMapToIntList(effects);
    }

    public List<Integer> getDefenceSelfCityBattleEffects(long userId) {
        RoyalUserInfo userInfo = RoyalService.instance.findRoyalUser(userId);
        List<Integer> list = this.getBattleEffects(userId);

        Map<Integer, Integer> effects = GameUtility.convertIntListToMap(list);
        int hpValue = RoyalService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.battleDefenderHp);
        if (hpValue != 0) {
            for (TechEffectType type : TechEffectType.hpTypes) {
                GameUtility.add(effects, type.id(), hpValue);
            }
        }

        int attValue = RoyalService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.battleDefenderAtt);
        if (attValue != 0) {
            for (TechEffectType type : TechEffectType.attTypes) {
                GameUtility.add(effects, type.id(), attValue);
            }
        }

        for (TechEffectType effectType : new TechEffectType[] { TechEffectType.battleTowerSpellCD, TechEffectType.battleTowerSpellAttack,
                TechEffectType.battleCityDefence ,TechEffectType.tqtb,TechEffectType.weak,TechEffectType.defenceWeak}) {
            int value = RoyalService.instance.getUserEffectValue(userInfo.getId(), effectType);
            if (value != 0) {
                GameUtility.add(effects, effectType.id(), value);
            }
        }
        
        return GameUtility.convertMapToIntList(effects);
    }

    public RoyalBattleResult finishBattle(RoyalBattle battle) {
        RoyalBattleResult battleResult = RoyalBattleResultService.instance.processBattle(battle);
        int battleStage = getBattleStage(battle.getStatus());
        RoyalBattleResultService.instance.processPvpResult(battleResult,battleStage,battle.getWarId(),battle.getStatus());
        RoyalMapNode mapNode = RoyalMapNodeManager.getInstance(battle.getWarId(),battle.getBattleField()).getMapNodeWrite(battle.getNodeId());
        // 防守方先处理，确定中立节点所属关系
        List<RoyalWarTroop> troops = new ArrayList<RoyalWarTroop>();
        for (RoyalWarTroop troopInfo : battleResult.troops) {
            if (battleResult.defenders.contains(troopInfo.getUserId())) {
                troops.add(troopInfo);
            }
        }
        for (RoyalWarTroop troopInfo : battleResult.troops) {
            if (battleResult.attackers.contains(troopInfo.getUserId())) {
                troops.add(troopInfo);
            }
        }
        for (RoyalWarTroop troopInfo : troops) {
            if (troopInfo.getSoldiers().isEmpty()) {
                RoyalTroopService.instance.safeRemove(troopInfo);
            } else if (battleResult.retreatUserIds.contains(troopInfo.getUserId())) {
                RoyalTroopService.instance.withdraw(troopInfo);
            } else {
                RoyalUserInfo troopUserInfo = RoyalService.instance.findRoyalUser(troopInfo.getUserId());
                boolean isEnemyNode = RoyalBattleService.instance.isEnemy(troopUserInfo, mapNode);
                boolean isDefender = battleResult.defenders.contains(troopUserInfo.getId());
                boolean win = (isDefender && !battleResult.isAttackerWin) || (!isDefender && battleResult.isAttackerWin);
                try {
                	 if (isEnemyNode) {
                         RoyalTroopService.instance.withdraw(troopInfo);
                     } else {
                         RoyalTroopService.instance.enterNode(troopInfo, mapNode);
                     }
                } catch (Exception e) {
                    LoggerService.debug("troop {} user {} enter node {} failed after battle {}", troopInfo.getId(), troopInfo.getUserId(), mapNode.getId(), battle.getId());
                    RoyalTroopService.instance.withdraw(troopInfo);
                }
            }
        }
        if (battle.isQuickFight()) {
            RoyalBattleResultService.instance.sendQuickFightResult(battle.getFirstAttackerTroopId(), mapNode, battleResult.isAttackerWin);
        }
        RoyalBattleService.instance.startWaitingAttack(mapNode, battle.getId());
        return battleResult;
    }

    public int getBattleStage(RoyalWarStatus status) {
    	if(status == RoyalWarStatus.Fight1S1 || status == RoyalWarStatus.Fight2S1 || status == RoyalWarStatus.Fight3S1)
    		return 1;
    	if(status == RoyalWarStatus.Fight1S2|| status == RoyalWarStatus.Fight2S2 || status == RoyalWarStatus.Fight3S2)
    		return 2;
    	if(status == RoyalWarStatus.Fight1S3 || status == RoyalWarStatus.Fight2S3 || status == RoyalWarStatus.Fight3S3)
    		return 3;
    	
		return 1;
	}

	// boss现在正在节点上,并且当前的boss战是有效的
    public boolean hasValidBossAttacking(RoyalMapNode mapNode) {
        boolean ret = false;
        return ret;

    }

    public void checkBattleIsFailed(RoyalMapNode mapNode) {
        if (mapNode.isInBattle()) {
            RoyalBattle battle = WorldRoyalBattleManager.getInstance(mapNode.getWarId(),mapNode.getBattleField()).getBattleRead(mapNode.getBattleId(),mapNode.getBattleField());
            if (battle == null || Time.nowLong() - battle.getFinishTime() > 60000 + battle.getCurrentJoinedTroopDataList().size() * 3000) {
                LoggerService.error("found failed battle , id {}, node {}", new Object[] { mapNode.getBattleId(), mapNode.getUserId() });
                failBattle(mapNode.getId(), mapNode.getWarId(),mapNode.getBattleField(), null);
            }
        }
    }

    public void failBattle(long nodeId, long warId, int battleField, Long specifyTroopId) {
        RoyalMapNode mapNode = RoyalMapNodeManager.getInstance(warId,battleField).getMapNodeWrite(nodeId);
        RoyalBattle battle = WorldRoyalBattleManager.getInstance(mapNode.getWarId(),mapNode.getBattleField()).getBattleWrite(mapNode.getBattleId(),mapNode.getBattleField());
        if (battle != null) {
            battle.delete();
        }
        mapNode.setInBattle(false);
        mapNode.update();

        Map<Long, Long> marchTroops = new HashMap<Long, Long>(mapNode.getMarchingTroops());
        for (long troopId : marchTroops.keySet()) {
            RoyalWarTroop troopInfo = RoyalTroopService.instance.getTroopInfo(troopId);
            if (troopInfo != null) {
                try {
                    RoyalTroopService.instance.withdraw(troopInfo);
                } catch (Exception e2) {
                    RoyalTroopService.instance.safeRemove(troopInfo);
                    LoggerService.error("withdraw failed after battle finished failed, troop id " + troopInfo.getId() + ", user " + troopInfo.getUserId(), e2);
                }
            } else {
                RoyalMapNodeTroopManager.removeMarchingTroop(nodeId, mapNode.getWarId(), battleField, troopId);
            }
        }
        Map<Long, Long> defendTroops = new HashMap<Long, Long>(mapNode.getDefendTroops());
        for (long troopId : defendTroops.keySet()) {
            RoyalWarTroop troopInfo = RoyalTroopService.instance.getTroopInfo(troopId);
            if (troopInfo != null) {
                try {
                    RoyalTroopService.instance.enterNode(troopInfo, mapNode);
                } catch (Exception e2) {
                    RoyalTroopService.instance.safeRemove(troopInfo);
                    LoggerService.error("enter node failed after battle finished failed, troop id " + troopInfo.getId() + ", user " + troopInfo.getUserId(), e2);
                }
            } else {
                RoyalMapNodeTroopManager.removeDefendingTroop(nodeId, mapNode.getWarId(), battleField, troopId);
            }
        }

        if (specifyTroopId != null) {
            if (marchTroops.containsKey(specifyTroopId) || defendTroops.containsKey(specifyTroopId)) {
                // 部队已经被清理过了,这里就不做第二次删除了
            } else {
                RoyalWarTroop troopInfo = RoyalTroopService.instance.getTroopInfo(specifyTroopId);
                if (troopInfo != null) {
                    try {
                        RoyalTroopService.instance.safeRemove(troopInfo);
                        LoggerService.debug("enter node failed after battle finished failed, warId=" + warId + " nodeId=" + nodeId + " troop id " + troopInfo.getId() + ", user " + troopInfo
                                .getUserId());
                    } catch (Exception e2) {
                        LoggerService.error("enter node failed after battle finished failed, warId=" + warId + " nodeId=" + nodeId + " troop id " + troopInfo.getId() + ", user " + troopInfo
                                .getUserId(), e2);
                    }
                } else {
                    RoyalMapNodeTroopManager.removeDefendingTroop(nodeId, mapNode.getWarId(), mapNode.getBattleField(), specifyTroopId);
                }
            }
        }
    }

    public List<Integer> getTitanBattleInfoFromBattleResult(RoyalBattleResult result, long userId) {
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
    
    public List<Integer> getTitanSkinInfoFromBattleResult(RoyalBattleResult result, long userId) {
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


    public List<Integer> getBattleTechsFromBattleResult(RoyalBattleResult result, long userId) {
        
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
    
    public Map<Long, List<Integer>> getBattleItemGidsFromBattleResult(RoyalBattleResult result) {
    	Map<Long, List<Integer>> battleItemGids = Maps.newHashMap();
        if (result.battle != null && result.battle.getFinalBattleData() != null) {
            BattleData data = result.battle.getFinalBattleData();

            for (BattleTroopData t : data.marchingTroops) {
                if (t.userView != null && t.userView.royalItems != null && t.userView.royalItems.size() > 0) {
                	battleItemGids.put(t.userId, t.userView.royalItems);
                }
            }
            for (BattleTroopData t : data.enteringTroops) {
            	if (t.userView != null && t.userView.royalItems != null && t.userView.royalItems.size() > 0) {
            		battleItemGids.put(t.userId, t.userView.royalItems);
                }
            }
            for (BattleTroopData t : data.joinedTroopDataList) {
            	if (t.userView != null  && t.userView.royalItems != null && t.userView.royalItems.size() > 0) {
            		battleItemGids.put(t.userId, t.userView.royalItems);
                }
            }
        }
        return battleItemGids;
    }

    public void finishRoyalMonsterBattle(RoyalBattle battle) {
        RoyalBattleResult battleResult = RoyalBattleResultService.instance.processBattle(battle);

        RoyalOptimizeManager.sendGetBattleResultMessage(battle, battleResult);

        RoyalActNode npcNode = (RoyalActNode) battleResult.mapNode;
        NpcConf conf = NpcConfManager.getInstance().getNpcConfig(npcNode.getGid(), npcNode.getLevel());
        if(conf == null){
            LoggerService.error("finishRoyalMonsterBattle npcNode.getGid() : {}", npcNode.getGid());
        }
        NpcBattleResult npcBattleResult = RoyalBattleResultService.instance.processActivityNpcResult(battle, battleResult, conf);
        Set<Long> attackers = battleResult.attackers;
        long firstAttackerId = attackers.iterator().next();
        RoyalUserInfo firstAttacker = RoyalService.instance.findRoyalUser(firstAttackerId);
        if (battle.isQuickFight()) {
            RoyalBattleResultService.instance.sendQuickFightResult(battle.getFirstAttackerId(), npcNode, battleResult.isAttackerWin);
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
        for (RoyalWarTroop troopInfo : battleResult.troops) {
            long userId = troopInfo.getUserId();
            long damageScore = 0;
            long damagePersent = 0;
            if (npcBattleResult.damageScoreMap.containsKey(userId)) {
                damageScore = npcBattleResult.damageScoreMap.get(userId);
                // 精确到小数点3位
                LoggerService.debug("finishRoyalMonsterBattle userDamageMap :{}",npcBattleResult.userDamageMap);
                damagePersent = (int) Math.round(npcBattleResult.userDamageMap.get(userId) * 1000);
                int score = (int) Math.ceil(npcBattleResult.userDamageMap.get(userId) * RoyalWarKillConfManager.getKillMonsterScore(npcNode.getLevel(),RoyalBattleService.instance.getBattleStage(battle.getStatus())));
                score = ConfigManager.getInstance().getRoyalWarConstantConf().processScore(score);
                List<Reward> rewards = Lists.newArrayList();
                rewards.add(new Reward(GlobalType.rwScore.id(), 0, score));
                mailUsers.add(userId);
                mailDamageScoreMap.put(userId, damageScore);
                mailPersentMap.put(userId, damagePersent);
                mailRewardsMap.put(userId, rewards);
                RoyalRewardService.instance.giveReward(userId, GlobalType.rwScore.id(), 0, score);
                RoyalBattleResultService.instance.createUserScoreLog(userId, score, battle.getWarId(), battle.getId(), npcNode.getBattleField(), battle.getStatus(), RoyalWarScoreType.npc);
            }
            if (battleResult.retreatUserIds.contains(userId)) {
                RoyalTroopService.instance.withdraw(troopInfo);
            } else {
                if (troopInfo.getSoldiers().isEmpty()) {
                    RoyalTroopService.instance.safeRemove(troopInfo);
                } else {
                    RoyalTroopService.instance.withdraw(troopInfo);
                }
            }
        }

        RoyalMailService.instance.sendActivityBossMail(mailUsers, mailDamageScoreMap, warriorConf.getHp(), mailPersentMap, conf.getSoldierGid(), npcNode.getLevel(), battleResult, mailRewardsMap,
                bossLeftHp, totalHp, false, null, null);

        if (battleResult.isAttackerWin) {
            RoyalNpcService.instance.deleteNpcAct(npcNode);
            LoggerService.debug("attack monster act sucess");
        } else {
            LoggerService.debug("attack monster act not dead left rate : {}" , npcBattleResult.bossLeftHpRate);
            double leftHp = 0;
            leftHp = npcBattleResult.bossLeftHpRate;
            RoyalNpcService.instance.updateNpcAct(npcNode, leftHp);
            RoyalBattleService.instance.startWaitingAttack(npcNode);
        }
    }
    
    private CityBattleRole getCityBattleRole(RoyalMapNode mapNode, long troopUserId) {
        if (mapNode.isCity()) {
            if (mapNode.getUserId() == troopUserId) {
                return CityBattleRole.defenceSelf;
            } else {
                if (isEnemy(mapNode.getUserId(), troopUserId,mapNode.getWarId())) {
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
