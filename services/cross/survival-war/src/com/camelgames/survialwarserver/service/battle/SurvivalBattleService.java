package com.camelgames.survialwarserver.service.battle;

import com.alibaba.fastjson.JSON;
import com.camelgames.doomsdayserver.BattleSeedGenerator;
import com.camelgames.doomsdayserver.GameEnums.BattleFieldPosition;
import com.camelgames.doomsdayserver.GameEnums.BattleType;
import com.camelgames.doomsdayserver.GameEnums.CityBattleRole;
import com.camelgames.doomsdayserver.GameEnums.EngineBattleType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.TrailTitanConf;
import com.camelgames.doomsdayserver.configs.TrailWarplaneConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarItemConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarMonsterConfig;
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
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalAlliInfo;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalUserInfo;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.survialwarserver.GameStorageManager;
import com.camelgames.survialwarserver.bean.SurvivalWarBuff;
import com.camelgames.survialwarserver.bean.SurvivalWarNodeMonster;
import com.camelgames.survialwarserver.bean.SurvivalWarTroop;
import com.camelgames.survialwarserver.rpc.RequestContext;
import com.camelgames.survialwarserver.schedule.SurvivalBattleFightEvent;
import com.camelgames.survialwarserver.schedule.SurvivalFinishBattleEvent;
import com.camelgames.survialwarserver.schedule.SurvivalScheduleEventManager;
import com.camelgames.survialwarserver.service.LoggerService;
import com.camelgames.survialwarserver.service.SurvivalBuffService;
import com.camelgames.survialwarserver.service.SurvivalFighterService;
import com.camelgames.survialwarserver.service.SurvivalNodeService;
import com.camelgames.survialwarserver.service.SurvivalOptimizeManager;
import com.camelgames.survialwarserver.service.SurvivalService;
import com.camelgames.survialwarserver.service.SurvivalSystemConfigService;
import com.camelgames.survialwarserver.service.SurvivalTitanService;
import com.camelgames.survialwarserver.service.SurvivalTroopService;
import com.camelgames.survialwarserver.service.SurvivalViewService;
import com.camelgames.survialwarserver.service.SurvivalWarMapService;
import com.camelgames.survialwarserver.service.SurvivalWarReplayService;
import com.camelgames.survialwarserver.world.SurvivalAllianceBattleNode;
import com.camelgames.survialwarserver.world.SurvivalAllianceBattleNodeManager;
import com.camelgames.survialwarserver.world.SurvivalBattle;
import com.camelgames.survialwarserver.world.SurvivalMapNode;
import com.camelgames.survialwarserver.world.SurvivalMapNodeManager;
import com.camelgames.survialwarserver.world.SurvivalMapNodeTroopManager;
import com.camelgames.survialwarserver.world.SurvivalMarchingTroop;
import com.camelgames.survialwarserver.world.SurvivalMarchingTroopManager;
import com.camelgames.survialwarserver.world.WorldSurvivalBattleManager;
import com.camelgames.survialwarserver.world.WorldSurvivalMessageManager;
import com.camelgames.survialwarserver.world.WorldSurvivalUser;
import com.camelgames.survialwarserver.world.WorldSurvivalUserManager;
import com.camelgames.survialwarserver.world.WorldSurvivalWar;
import com.camelgames.survialwarserver.world.WorldSurvivalWarManager;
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
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

public class SurvivalBattleService {
    public static SurvivalBattleService instance;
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

    public SurvivalBattleService() {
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

    public void joinBattle(SurvivalWarTroop troopInfo, SurvivalMapNode mapNode) {
        List<SurvivalWarTroop> troops = new ArrayList<SurvivalWarTroop>();
        troops.add(troopInfo);

        joinBattle(troops, mapNode, null);
    }

    public void joinBattle(List<SurvivalWarTroop> troopInfos, SurvivalMapNode mapNode, List<Long> watingAttackRemovedTroopIds) {
        SurvivalBattle battle = WorldSurvivalBattleManager.getInstance(mapNode.getWarId()).getBattleWrite(mapNode.getBattleId());
        boolean needFight = false;
        List<Long> joinAlliances = new ArrayList<>();
        if (!mapNode.isSurvivalMonster()) {
            joinAlliances.add(mapNode.getAllianceId());
        }
        for (SurvivalWarTroop troopInfo : troopInfos) {
            if (battle.getCurrentJoinedTroopIds().contains(troopInfo.getId())) {
                LoggerService.debug("ignore joined troop in joinBattle {} user {} node {}", troopInfo.getId(), troopInfo.getUserId(), mapNode.getId());
                continue;
            }
            needFight = true;
            if (battle.getCurrentJoinedTroopIds().isEmpty() && troopInfo.getEndMarchTime() > battle.getStartTime()) { // 修正到达时间有误差导致快速战斗无法获取进攻方部队的问题
                LoggerService.info("troop {} end march time < battle start time", troopInfo.getId());
                troopInfo.setEndMarchTime(battle.getStartTime());
                SurvivalTroopService.instance.update(troopInfo);
            }
            SurvivalMapNodeTroopManager.removeWaitingAttackTroop(mapNode.getId(), mapNode.getWarId(), troopInfo.getId(),watingAttackRemovedTroopIds);
            if (SurvivalBattleService.instance.isEnemy(troopInfo, mapNode)) {
                if (battle.getFirstAttackerId() == UserInfo.NO_USER) {
                    battle.setFirstAttackerId(troopInfo.getUserId());
                    battle.setFirstAttackerTroopId(troopInfo.getId());
                    WorldSurvivalUser firstAttacker = WorldSurvivalUserManager.getInstance().getUserRead(troopInfo.getUserId());
                    if (firstAttacker != null && firstAttacker.hasAlliance()) {
                        joinAlliances.add(firstAttacker.getAllianceId());
                    }
                    
                    long lastPathNode = troopInfo.getFromNodeId();
                    battle.setFirstAttackerPosNodeId(lastPathNode);
                    if(mapNode.isSurvivalMonster()) {
                    	battle.setType(BattleType.SurvivalMonster);
                    }
                    
                } else if (isEnemy(troopInfo.getUserId(), battle.getFirstAttackerId())) {
                    throw RPCExceptions.unknow();
                }
//                if(troopInfo.getItemGids() != null && troopInfo.getItemGids().size() > 0) {
//            		List<Integer> afterJoinItemGids = Lists.newArrayList();
//            		for(Integer itemGid : troopInfo.getItemGids()) {
//            			if(itemGid > 0) {
//            				afterJoinItemGids.add(itemGid * -1);//乘以-1 代表这个道具是不需要返还的
//            			}
//            		}
//            		troopInfo.setItemGids(afterJoinItemGids);
//            		LoggerService.debug("joinBattle user:{},itemGids:{}",troopInfo.getUserId(),troopInfo.getItemGids());
//                	SurvivalTroopService.instance.update(troopInfo);
//                }

            }
        }
        if (needFight) {
            battle.update();
            for (long aid : joinAlliances) {
                SurvivalAllianceBattleNode alliance = SurvivalAllianceBattleNodeManager.getInstance().getAllianceWrite(aid);
                if (alliance != null) {
                    alliance.addBattleNode(mapNode.getId(), mapNode.getWarId());
                    alliance.update();
                }
            }
            fight(battle, watingAttackRemovedTroopIds);
        }
    }

    public void waitBattle(SurvivalWarTroop troopInfo) {
        waitBattle(Lists.newArrayList(troopInfo));
    }

    public void waitBattle(List<SurvivalWarTroop> troopInfos) {
        for (SurvivalWarTroop troopInfo : troopInfos) {
            SurvivalTroopService.instance.setTroopStatus(troopInfo, TroopStatus.waitingAttack);
            SurvivalTroopService.instance.addWaitingAttackTroopInNode(troopInfo);
        }
    }

    public RPCWatchBattle.Response watchBattle(long watcherUserId, SurvivalMapNode mapNode) {
        SurvivalBattle battle = WorldSurvivalBattleManager.getInstance(mapNode.getWarId()).getBattleRead(mapNode.getBattleId());
        if (battle == null) {
            mapNode = SurvivalMapNodeManager.getInstance(mapNode.getWarId()).getMapNodeWrite(mapNode.getId());
            mapNode.setInBattle(false);
            mapNode.update();
            return null;
        } else {
            WorldSurvivalBattleManager.getInstance(mapNode.getWarId()).addWatcher(mapNode.getBattleId(), watcherUserId);
            WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserWrite(watcherUserId);
            user.addWatchBattleId(battle.getId());
            user.update();

            RPCWatchBattle.Response ret = WorldSurvivalBattleManager.getInstance(mapNode.getWarId()).getWatchBattleCache(battle.getId());
            if (ret == null || Time.nowInt() - ret.createTime > 2) {
                ret = new RPCWatchBattle.Response();
                ret.battleData = battle.getCurrentBattleData().copy();
                if (!SurvivalSystemConfigService.instance.isWatchBattleOptimize()) {
                    //这个是历史代码，理论上watchBattle可以直接用 battle.getCurrentBattleData()中缓存的marchingTroops数据，不需要到数据库从新去获取
                    ret.battleData.marchingTroops = getArmyDataList(mapNode, null);
                }
                ret.battleData.retreatUsers = new ArrayList<BattleRetreatUser>();
                for (BattleRetreatUser retreatedUser : battle.getRetreatUsers()) {
                    if (!ret.battleData.retreatedUserSoldiers.containsKey(retreatedUser.userId)) {
                        ret.battleData.retreatUsers.add(retreatedUser);
                    }
                }
                
                ret.battleData.attackerLastPathSWNodeId = battle.getFirstAttackerPosNodeId();

                ret.battleData.users = this.getBattleUserList(battle.getCurrentJoinedTroopDataList(), battle, mapNode);
                ret.battleData.skipFrame = (int) (((Time.nowLong() - battle.getStartTime()) / ConstantConfig.battle_frame_time) - battle.getCurrentBattleData().snapData.frameCount);

                List<BattleTroopData> allTroopData = new ArrayList<BattleTroopData>();
                allTroopData.addAll(ret.battleData.joinedTroopDataList);
                allTroopData.addAll(ret.battleData.marchingTroops);

                ret.battleData.attacker = battle.getFirstAttackerId();
                ret.battleData.defender = battle.getFirstDefenderId();
                
                ret.battleData.setArmySourceId();

                ret.survivalNodeId = mapNode.getId();
                ret.createTime = Time.nowInt();
                
                ret.battleData.marchingTroops = allTroopData;
                
                SurvivalViewService.instance.fillResponseMessage(ret);
                WorldSurvivalBattleManager.getInstance(mapNode.getWarId()).setWatchBattleCache(battle.getId(), ret);
                LoggerService.debug("set watchbattle cache {} {}", battle.getId(), watcherUserId);
            } else {
                LoggerService.debug("reuse watchbattle cache {} {}", battle.getId(), watcherUserId);
            }

            WorldSurvivalMessageManager.instance.sendToUser(watcherUserId, ret);
            return ret;
        }
    }

    public SurvivalBattle startBattle(SurvivalMapNode mapNode) {
        mapNode = SurvivalMapNodeManager.getInstance(mapNode.getWarId()).getMapNodeWrite(mapNode.getId());
        long startTime = Time.nowLong();
        SurvivalBattle battle = mapNode.createBattle();
        if (mapNode.isSurvivalMonster()) {
            List<SurvivalWarNodeMonster> monsters = SurvivalWarMapService.instance.findMonsters(mapNode.getWarId(), (int) mapNode.getId());
            battle.setFirstDefenderId(monsters.get(0).getId() * -1);
        } else {
            battle.setFirstDefenderId(mapNode.getFirstDefenceUser());
        }
        battle.setStartTime(startTime);
        battle.setInitRandomSeed((int) (startTime % (30 * 24 * 3600) + battle.hashCode()));
        battle.setBattleSeed(BattleSeedGenerator.createRandomSeed());
        battle.setCurrentBattleData(this.createInitBattleData(mapNode, battle));
        battle.create();
        mapNode.setInBattle(true);
        mapNode.update();

        for (SurvivalWarTroop troopInfo : SurvivalTroopService.instance.getDefendTroopList(mapNode.getId(), mapNode.getWarId())) {
            SurvivalTroopService.instance.setTroopStatus(troopInfo, TroopStatus.battle);
        }
        LoggerService.debug("battle {} started", battle.getId());
        return battle;
    }

    public Map<Long, ViewUserSimple> getBattleUserList(List<BattleTroopData> armies, SurvivalBattle battle, SurvivalMapNode node) {
        Map<Long, ViewUserSimple> ret = new HashMap<Long, ViewUserSimple>();
        for (BattleTroopData army : armies) {
            long userId = army.userId;
            ViewUserSimple view = null;
            SurvivalWarTroop troopInfo = SurvivalTroopService.instance.getTroopInfo(army.troopId);
            if (troopInfo == null) {
                LoggerService.debug("getBattleUserList troopinfo is null userId:{} ,troopId:{}", userId, army.troopId);
                continue;
            }

            if (userId  < 0) {
                if (battle.isSurvivalMonster()) {
                    view = army.userView;
                } else {
                    view = SurvivalViewService.instance.createNpcView(userId);
//                    view.x = SurvivalMapNode.idToX(troopInfo.getFromNodeId());
//                    view.y = SurvivalMapNode.idToY(troopInfo.getFromNodeId());
                    view.armySourceId = army.armySourceId;
                    view.name = army.userView.name;
                }
            } else {
                CityBattleRole role = getCityBattleRole(node, troopInfo.getUserId());
                boolean isAttack = isEnemy(troopInfo, node);
                view = SurvivalViewService.instance.createBattleUserView(userId, role, troopInfo.getFighterId(),node,isAttack,troopInfo.getItemGids());
            }
            ret.put(army.userId, view);
        }
        return ret;
    }

    private List<BattleTroopData> getArmyDataList(SurvivalMapNode mapNode, List<Long> watingAttackRemovedTroopIds) {
        SurvivalBattle battle = WorldSurvivalBattleManager.getInstance(mapNode.getWarId()).getBattleRead(mapNode.getBattleId());

        List<BattleTroopData> ret = new ArrayList<BattleTroopData>();
        List<SurvivalWarTroop> troopInfos = new ArrayList<SurvivalWarTroop>();
        for (SurvivalWarTroop troopInfo : SurvivalTroopService.instance.getDefendTroopList(mapNode.getId(), mapNode.getWarId())) {
            if (!battle.getCurrentJoinedTroopIds().contains(troopInfo.getId())) {
                troopInfos.add(troopInfo);
            }
        }
        GameUtility.randomSort(troopInfos);
        LoggerService.debug("get army list, node {}, marching troop {}", new Object[] { mapNode.getId(), JsonUtils.toString(mapNode.getMarchingTroops()) });
        
        
        List<SurvivalWarTroop> marchingTroopsA = Lists.newArrayList(); // 已经从watingAttack中移出的marchingTroopsA
        List<SurvivalWarTroop> marchingTroopsB = Lists.newArrayList(); // 未从watingAttack中移出的marchingTroopsB
        for (long troopId : mapNode.getMarchingTroops().keySet()) {
            SurvivalWarTroop troopInfo = SurvivalTroopService.instance.getTroopInfo(troopId);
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
        Collections.sort(marchingTroopsA, new Comparator<SurvivalWarTroop>() {
            @Override
            public int compare(SurvivalWarTroop o1, SurvivalWarTroop o2) {
                return Long.compare(o1.getEndMarchTime(), o2.getEndMarchTime());
            }
        });
        Collections.sort(marchingTroopsB, new Comparator<SurvivalWarTroop>() {
            @Override
            public int compare(SurvivalWarTroop o1, SurvivalWarTroop o2) {
                return Long.compare(o1.getEndMarchTime(), o2.getEndMarchTime());
            }
        });
        List<SurvivalWarTroop> marchingTroops = new ArrayList<SurvivalWarTroop>();
        marchingTroops.addAll(marchingTroopsA);
        marchingTroops.addAll(marchingTroopsB);
        
        for (SurvivalWarTroop troopInfo : marchingTroops) {
            if (troopInfo.getId() != battle.getFirstAttackerTroopId()) {
                continue;
            }
            if (!battle.getCurrentJoinedTroopIds().contains(troopInfo.getId())) {
                troopInfos.add(troopInfo);
            }
        }

        for (SurvivalWarTroop troopInfo : marchingTroops) {
            if (troopInfo.getId() == battle.getFirstAttackerTroopId()) {
                continue;
            }
            boolean canJoin = false;

            if (!battle.getCurrentJoinedTroopIds().contains(troopInfo.getId())) {
            	boolean joined = false;
                for (SurvivalWarTroop joinedTroop : troopInfos) {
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
            if (canJoin) {
                troopInfos.add(troopInfo);
            }
        }

        for (SurvivalWarTroop troopInfo : troopInfos) {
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
        if (mapNode.isSurvivalMonster()) {
            ret.addAll(getMonsterTroopData(mapNode));
        }
        return ret;
    }

    private List<BattleTroopData> getMonsterTroopData(SurvivalMapNode node) {
        List<BattleTroopData> ret = new ArrayList<>();
        WorldSurvivalWar war = WorldSurvivalWarManager.getInstance().getWarRead(node.getWarId());
        int openDay = (int)war.getServerOpenTime();
        List<SurvivalWarNodeMonster> monsters = SurvivalWarMapService.instance.findMonsters(node.getWarId(), (int) node.getId());
        for (SurvivalWarNodeMonster monster : monsters) {
            SurvivalWarMonsterConfig monsterConfig = ConfigManager.getInstance().getSurvivalWarMonsterConfigMap().get(monster.getGid());
            Map<Integer, Integer> soldierMap = Maps.newHashMap(monster.getSoldierMap());
            List<Integer> titanGids = monsterConfig.getTitans();
            Map<Integer, List<Integer>> titanBattleInfo = new HashMap<>();
            Map<Integer, Integer> battleTech = GameUtility.convertIntListToMap(monsterConfig.getEffects(openDay));
            for (int gid : titanGids) {
                TrailTitanConf conf = ConfigManager.getInstance().getTitanConf(gid);
                if (conf != null) {
                    soldierMap.put(conf.getGid(), 1);
                    titanBattleInfo.put(conf.getTypeId(), SurvivalTitanService.instance.getTitanBattleInfo(conf.getTypeId(), conf.getStage() - 1, conf.getSkillLevel() - 1,
                            conf.getEquipSkillLevel() - 1));
                    battleTech = GameUtility.add(battleTech, SurvivalTitanService.instance.getTitanEffect(conf.getTypeId(), conf.getStage() - 1, conf.getSkillLevel() - 1, conf.getEquipPartLevel() - 1));
                }
            }
            List<Integer> fighterBattleInfo = new ArrayList<>();
            Integer fighterAdvanceLevel = null;
            TrailWarplaneConf conf = ConfigManager.getInstance().getTrailWarplaneConf(monsterConfig.getWarplane());
            if (conf != null) {
                soldierMap.put(conf.getGid(), 1);
                fighterBattleInfo = SurvivalFighterService.instance.getFighterSkillEffect(conf.getStage() - 1, conf.getSkillLevel() - 1);
                fighterAdvanceLevel = Math.min((conf.getStage() - 1) / 10, 7);
                battleTech = GameUtility.add(battleTech, SurvivalFighterService.instance.getFighterEffects(conf.getGid(), conf.getStage() - 1, conf.getSkillLevel() - 1));
            }
            TroopFormation formation = new TroopFormation(monster.getId() * -1, soldierMap);
            BattleTroopData troopData = new BattleTroopData();
            troopData.troopId = monster.getId() * -1;
            troopData.userId = monster.getId() * -1;
            troopData.armyId = -1;
            troopData.armySourceId = UserInfo.SW_MONSTER;
            troopData.arriveTime = 0;
            troopData.arriveFrame = 0;
            int gid = monster.getGid();
            SurvivalWarMonsterConfig mConf = ConfigManager.getInstance().getSurvivalWarMonsterConfigMap().get(gid);
            ViewUserSimple userView = new ViewUserSimple();
            userView.id = monster.getId() * -1;
            userView.x = 0;
            userView.y = 0;
            userView.armySourceId = UserInfo.SW_MONSTER;
            userView.name = mConf.getName();
            //节点怪也受buff影响
            List<SurvivalWarBuff> nodeBuffs = SurvivalBuffService.instance.findBuffs(node.getWarId(), node.getId());
    		Map<Integer, Integer> buffMap = Maps.newHashMap();
        	for(SurvivalWarBuff buff : nodeBuffs) {
        		int buffGid = buff.getGid();
        		if(buffGid != GlobalType.itemSurvivalNodeStrengthen.id() && buffGid != GlobalType.itemSurvivalNodeWeak.id()) {
        			continue;
        		}
        		int buffCount = buffMap.containsKey(buffGid) ? buffMap.get(buffGid) : 0;
        		buffCount += 1;
        		SurvivalWarItemConf itemConf = ConfigManager.getInstance().getSurvivalWarItemConfMap().get(buffGid);
        		buffCount = Math.min(buffCount, itemConf.getMaxBuffCount());
        		buffMap.put(buffGid, buffCount);
        		LoggerService.debug("createBattleUserView user:{},buff:{},count:{}",userView.id,buff.getId(),buff.getCount());
        	}
        	userView.survivalNodeBuffs = GameUtility.convertMapToIntList(buffMap);
        	LoggerService.debug("createBattleUserView user:{},buffMap:{},nodeBuffs:{}",userView.id,buffMap,nodeBuffs.size());
            troopData.userView = userView;
            userView.titanBattleInfo = GameUtility.convertTitanBattleInfoToList(titanBattleInfo);
            userView.fighterBattleInfo = fighterBattleInfo;
            if (fighterAdvanceLevel != null) {
                userView.fighterAdvanceLevel = fighterAdvanceLevel;
            }
            userView.battleTechs = GameUtility.convertMapToIntList(TechEffectType.convertGlobalEffects(battleTech));
            formation.buildData(troopData, BattleFieldPosition.top);
            ret.add(troopData);
        }
        return ret;
    }

    public BattleTroopData buildBattleTroopDataInSpeedUp(SurvivalBattle battle, SurvivalWarTroop troopInfo) {
        int arrivedFrame = (int) Math.max(0, ((troopInfo.getEndMarchTime() - battle.getStartTime()) / ConstantConfig.battle_frame_time));
        BattleTroopData troopData = new BattleTroopData();
        troopData.arriveFrame = arrivedFrame;
        troopData.troopId = troopInfo.getId();
        troopData.speedupData = true;
        troopData.userId = troopInfo.getUserId();

        return troopData;
    }

    public BattleTroopData buildBattleTroopData(SurvivalBattle battle, SurvivalMapNode mapNode, SurvivalWarTroop troopInfo) {
        int armyId = getArmyId(battle.getCurrentBattleData(), troopInfo);
        long arrivedTime = troopInfo.getEndMarchTime();
        int arrivedFrame = (int) Math.max(0, ((troopInfo.getEndMarchTime() - battle.getStartTime()) / ConstantConfig.battle_frame_time));
        TroopFormation formation = new TroopFormation(troopInfo.getUserId(), troopInfo.getSoldiers(), troopInfo.isRallyTroop());
        WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserRead(troopInfo.getUserId());
        long armySourceId = user.getBattleArmySourceId();
        BattleTroopData troopData = new BattleTroopData();
        troopData.troopId = troopInfo.getId();
        troopData.userId = troopInfo.getUserId();
        CityBattleRole role = getCityBattleRole(mapNode, troopInfo.getUserId());
        troopData.isAttack = isEnemy(troopInfo, mapNode);
        troopData.userView = SurvivalViewService.instance.createBattleUserView(troopInfo.getUserId(),role,troopInfo.getFighterId(),mapNode,troopData.isAttack,troopInfo.getItemGids());
        troopData.armyId = armyId;
        troopData.armySourceId = armySourceId;
        troopData.arriveTime = arrivedTime;
        troopData.arriveFrame = arrivedFrame;
        BattleFieldPosition pos = isEnemy(troopInfo, mapNode) ? BattleFieldPosition.bottom : BattleFieldPosition.top;
        formation.buildData(troopData, pos);
        return troopData;
    }

    public void fight(SurvivalBattle battle, List<Long> watingAttackRemovedTroopIds) {
        battle = WorldSurvivalBattleManager.getInstance(battle.getWarId()).getBattleWrite(battle.getId());
        SurvivalMapNode mapNode = SurvivalMapNodeManager.getInstance(battle.getWarId()).getMapNodeWrite(battle.getNodeId());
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
        BattleData battleData = SurvivalBattleService.instance.createInitBattleData(mapNode, battle);
        battleData.marchingTroops = troopDataList;
        battleData.retreatUsers = battle.getRetreatUsers();
        
        battleData.attacker = battle.getFirstAttackerId();
        battleData.defender = battle.getFirstDefenderId();
        if (battleData.defender > 0 && GlobalConf.instance.getPvpDamageRate() != 0) {
            battleData.pvpDamageRate = GlobalConf.instance.getPvpDamageRate();
        }
        
//        battleData.attackerLastPathX = battle.getFirstAttackerPosX();
//        battleData.attackerLastPathY = battle.getFirstAttackerPosY();

        battleData.attackerLastPathSWNodeId = battle.getFirstAttackerPosNodeId();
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
        for (SurvivalWarTroop joinedTroop : getBattleJoinedTroopList(battle.getCurrentBattleData())) {
            if (joinedTroop.getStatus() != TroopStatus.battle) {
                SurvivalTroopService.instance.setTroopStatus(joinedTroop, TroopStatus.battle);
            }
            joinedTroop.setEndBattleTime(battle.getFinishTime());
            SurvivalTroopService.instance.update(joinedTroop);
        }
        // bug 集结部队到达目标节点后开始战斗,参与集结的部队显示倒计时为00:00
//        for (SurvivalWarTroop joinedTroop : getBattleJoinedTroopList(battle.getCurrentBattleData())) {
//            if (joinedTroop.isRallyLeader()) {
//                for (SurvivalWarTroop partnerTroop : SurvivalRallyService.instance.getPartnerTroops(joinedTroop)) {
//                    SurvivalCommonResponse.addUpdateView(partnerTroop.getUserId(), SurvivalViewService.instance.createRallyTroopView(joinedTroop));
//                }
//            }
//        }
        SurvivalFinishBattleEvent event = null;
        if (quickFight) {
            event = new SurvivalFinishBattleEvent(battle, 0);
        } else {
            event = new SurvivalFinishBattleEvent(battle);
        }
        SurvivalScheduleEventManager.instance.submit(event);

    }

    public List<SurvivalWarTroop> getBattleJoinedTroopList(BattleData battleData) {
        List<SurvivalWarTroop> ret = new ArrayList<SurvivalWarTroop>();
        for (BattleTroopData troopData : battleData.joinedTroopDataList) {
            if (troopData.troopId == SurvivalWarTroop.NPC_TROOP_ID) {
                continue;
            }
            SurvivalWarTroop joinedTroop = SurvivalTroopService.instance.getTroopInfo(troopData.troopId);
            if (joinedTroop == null) {
                LoggerService.debug("fight error troopId:{} is null, battleId:{}", troopData.troopId, battleData.id);
            } else {
                ret.add(joinedTroop);
            }
        }
        return ret;
    }

    private boolean checkQuickFight(SurvivalBattle battle, List<BattleTroopData> troopDataList) {
        long mapNodeId = battle.getNodeId();
        SurvivalMapNode mapNode = SurvivalMapNodeManager.getInstance(battle.getWarId()).getMapNodeRead(mapNodeId);
        long attackerPower = 0;
        long defencerPower = 0;
        for (BattleTroopData troopData : troopDataList) {
            if ((troopData.userId < 0 && battle.isSurvivalMonster())) {
                Map<Integer, Double> npcWarriorMap = new HashMap<Integer, Double>();
                for (BattleTroopWarriorData d : troopData.warriors) {
                    npcWarriorMap.putAll(d.soldiers);
                }
                defencerPower += WarriorConfManager.getInstance().getWarriorPowerDouble(npcWarriorMap);
            } else {
            	LoggerService.debug("checkQuickFight troopUid:{},troopId:{}",troopData.userId,troopData.troopId);
                SurvivalWarTroop troopInfo = SurvivalTroopService.instance.getTroopInfo(troopData.troopId);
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

    private int getArmyId(BattleData initBattleData, SurvivalWarTroop troopInfo) {
        SurvivalUserInfo user = SurvivalService.instance.findSurvivalUser(troopInfo.getUserId());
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
            boolean javaBattleEngine = SurvivalSystemConfigService.instance.isOpenJavaBattleEngine();
            RPCBattleFight.Response response = javaBattleEngine
                    ? JavaBattleEngineWrapper.processFightRequest(request) : engineWrapper.processFightRequest(request);
            LoggerService.debug("fight request duration: " + (Time.nowLong() - time) + "ms, use java " + javaBattleEngine);

            if (SurvivalSystemConfigService.instance.enableDebugBattleEngineTest()) {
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

    public BattleData createInitBattleData(SurvivalMapNode mapNode, SurvivalBattle battle) {
        BattleData data = new BattleData();
        data.snapData.timeNotCounted = 0;
        data.snapData.itemId = 0;
        data.snapData.frameCount = 0;
        data.snapData.startTime = battle.getStartTime();
        data.snapData.randomSeed = battle.getBattleSeed();
        data.id = battle.getId();
        data.maxWarriorInBattle = ConstantConfig.max_warrior_in_battle;
        data.battleType = EngineBattleType.crossMine.id();
//        data.disableTech = mapNode.isNpc1();
        return data;
    }

    public BattleReport getBattleReport(long id) {
        long realId = id / 10000;
        int serverId = (int) (id % 10000);
        JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
        return dbTool.get(BattleReport.class, realId);
    }

    public void removeMarchingArmyToBattle(SurvivalMapNode node, SurvivalMarchingTroop marchingTroop) {
        SurvivalWarTroop troopInfo = SurvivalTroopService.instance.getTroopInfo(marchingTroop.getId());
        if (troopInfo.getStatus() == TroopStatus.battle) {
            throw RPCExceptions.unknow();
        }

        SurvivalBattle battle = WorldSurvivalBattleManager.getInstance(node.getWarId()).getBattleRead(node.getBattleId());
        if (battle.getWatcherIds().size() > 0) {
            SurvivalBattleService.instance.deleteMarchingArmyToBattleWatcher(node, marchingTroop.getId());
        }

        if (battle.willJoin(marchingTroop.getId())) {
            SurvivalScheduleEventManager.instance.submit(new SurvivalBattleFightEvent(battle.getId(), 0));
        }
        WorldSurvivalBattleManager.getInstance(node.getWarId()).setWatchBattleCache(battle.getId(), null);
    }

    public void addMarchingArmyToBattleWatcher(SurvivalMapNode toNode, long troopId, boolean fullData) {
        SurvivalBattle battle = WorldSurvivalBattleManager.getInstance(toNode.getWarId()).getBattleRead(toNode.getBattleId());
        SurvivalMarchingTroop troop = SurvivalMarchingTroopManager.getInstance(toNode.getWarId()).getTroopRead(troopId);
        if (battle.getWatcherIds().size() > 0 && battle.getFinishTime() > troop.getEndMarchTime()) {
            SurvivalWarTroop troopInfo = SurvivalTroopService.instance.getTroopInfo(troop.getId());
            BattleTroopData armyData = null;
            if (fullData) {
                armyData = this.buildBattleTroopData(battle, toNode, troopInfo);
            } else {
                armyData = this.buildBattleTroopDataInSpeedUp(battle, troopInfo);
            }
            SurvivalOptimizeManager.sendAddMarchingTroopMessage(battle, armyData, toNode);
        }
        WorldSurvivalBattleManager.getInstance(toNode.getWarId()).setWatchBattleCache(battle.getId(), null);
    }

    public void deleteMarchingArmyToBattleWatcher(SurvivalMapNode toNode, long troopId) {
        SurvivalBattle battle = WorldSurvivalBattleManager.getInstance(toNode.getWarId()).getBattleRead(toNode.getBattleId());
        SurvivalMarchingTroop troop = SurvivalMarchingTroopManager.getInstance(toNode.getWarId()).getTroopRead(troopId);
        if (battle.getWatcherIds().size() > 0 && battle.getFinishTime() > troop.getEndMarchTime()) {
            SurvivalOptimizeManager.sendDeleteMarchingTroop(battle.getWatcherIds(), troop.getId(), battle.getId());
        }
        WorldSurvivalBattleManager.getInstance(toNode.getWarId()).setWatchBattleCache(battle.getId(), null);
    }

    public boolean isEnemy(long user1Id, long user2Id) {
        if (user1Id == user2Id) {
            return false;
        }
        if (user1Id <= UserInfo.SW_MONSTER || user2Id <= UserInfo.SW_MONSTER) {
            return true;
        }
        if (user1Id == UserInfo.NO_USER || user2Id == UserInfo.NO_USER) {
            return false;
        }

        WorldSurvivalUser user1 = WorldSurvivalUserManager.getInstance().getUserRead(user1Id);
        WorldSurvivalUser user2 = WorldSurvivalUserManager.getInstance().getUserRead(user2Id);
        return !user1.hasAlliance() || !user2.hasAlliance() || user1.getAllianceId() != user2.getAllianceId();
    }
    
    public boolean isEnemy(SurvivalUserInfo user, SurvivalMapNode node) {
        return isEnemy(user.getId(), node);
    }
    
    public boolean isEnemy(long userId, SurvivalMapNode node) {
    	if (userId == UserInfo.NO_USER) {
            return false;
        }
    	WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserRead(userId);
        if (user == null) {
            return false;
        }
        if (node.isSurvivalMonster()) {
            return true;
        } else {
        	return isEnemy(userId, node.getUserId());
        }
    }
    
    public boolean isEnemy(SurvivalWarTroop troopInfo, SurvivalMapNode mapNode) {
        long userId = troopInfo.getUserId();
        if (userId == UserInfo.NPC_USER) {
            return isEnemy(userId, mapNode);
        } else {
            return isEnemy(troopInfo.getUserId(), mapNode);
        }
    }

    public boolean isEnemy(SurvivalWarTroop troopInfo1, SurvivalWarTroop troopInfo2) {
        return isEnemy(troopInfo1.getUserId(), troopInfo2.getUserId());
    }

    public boolean isEnemy(SurvivalUserInfo userInfo, SurvivalAlliInfo allianceInfo) {
        return !userInfo.hasAlliance() || allianceInfo == null || userInfo.getAllianceId() != allianceInfo.getId();
    }

    public RPCRetreatBattle.Response startRetreatBattle(SurvivalBattle battle, SurvivalMapNode mapNode, long userId) {
        battle = WorldSurvivalBattleManager.getInstance(battle.getWarId()).getBattleWrite(battle.getId());
        for (BattleRetreatUser quitingUser : battle.getRetreatUsers()) {
            if (quitingUser.userId == userId) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }
        }
        WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserRead(userId);
        BattleRetreatUser retreatUser = new BattleRetreatUser();
        retreatUser.time = Time.nowLong() + ConstantConfig.battle_retreat_time * Time.Second;
        retreatUser.frame = (int) ((retreatUser.time - battle.getStartTime()) / ConstantConfig.battle_frame_time);
        retreatUser.userId = userId;
        retreatUser.armySourceId = user.getBattleArmySourceId();
        battle.addRetreatUser(retreatUser);
        battle.update();
        SurvivalScheduleEventManager.instance.submit(new SurvivalBattleFightEvent(battle.getId(), retreatUser.time));
        List<Long> watchers = new ArrayList<Long>(battle.getWatcherIds());
        watchers.remove(userId);
        SurvivalOptimizeManager.sendRetreatBattleMessage(watchers, retreatUser, mapNode);
        RPCRetreatBattle.Response response = SurvivalViewService.instance.createRetreatBattleMessage(retreatUser, mapNode);
        return response;
    }

    public void unwatchBattle(long userId, long battleId) {
        WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserWrite(userId);
        WorldSurvivalBattleManager.getInstance(SurvivalMapNode.getWarIdByBattleId(battleId)).removeWatcher(battleId, userId);
        user.removeWatchBattleId(battleId);
        user.update();
    }

    public void unwatchAllBattle(long userId) {
        WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserWrite(userId);
        List<Long> battleIds = Lists.newArrayList(user.getWatchBattleIds());
        for (long battleId : battleIds) {
            unwatchBattle(userId, battleId);
        }
    }

    public boolean hasAttacking(SurvivalMapNode node) {
//        boolean isEmptyNpc9Node = node.getDefendTroops().isEmpty() && node.isNpc9();
//        if (isEmptyNpc9Node && !node.getMarchingTroops().isEmpty()) {
//            return true;
//        }
        for (long troopId : node.getMarchingTroops().keySet()) {
            Long userId = node.getMarchingTroops().get(troopId);
            if (isEnemy(userId, node)) {
                return true;
            }
        }
        return false;
    }

    private boolean hasUserTroop(List<SurvivalWarTroop> troops, long userId) {
        for (SurvivalWarTroop troop : troops) {
            if (troop.getUserId() == userId) {
                return true;
            }
        }
        return false;
    }
    
    public void startWaitingAttack(SurvivalMapNode mapNode) {
        startWaitingAttack(mapNode, null);
    }

    public void startWaitingAttack(SurvivalMapNode mapNode, Long battleId) {
    	 if (battleId != null) {
             LoggerService.debug("battleId {} loopIdx waitingAttackTroops {}", battleId, JSON.toJSONString(mapNode.getWaitingAttackTroops()));
         }
         List<Long> watingAttackRemovedTroopIds = Lists.newArrayList();
    	
        while (!mapNode.getWaitingAttackTroops().isEmpty()) {
            long firstTroopId = mapNode.getWaitingAttackTroops().keySet().iterator().next();
            long firstUserId = mapNode.getWaitingAttackTroops().get(firstTroopId);
            SurvivalWarTroop firstTroopInfo = SurvivalTroopService.instance.getTroopInfo(firstTroopId);
            if (isEnemy(firstTroopInfo, mapNode)) {
                boolean isRallyAttack = firstTroopInfo.isRallyTroop();
                List<SurvivalWarTroop> attackTroops = new ArrayList<SurvivalWarTroop>();
                attackTroops.add(firstTroopInfo);
                for (long troopId : mapNode.getWaitingAttackTroops().keySet()) {
                    long userId = mapNode.getWaitingAttackTroops().get(troopId);
                    SurvivalWarTroop troopInfo = SurvivalTroopService.instance.getTroopInfo(troopId);
                    if (!isEnemy(troopInfo, firstTroopInfo) && !hasUserTroop(attackTroops, troopInfo.getUserId())) {
                        if (!isRallyAttack && !troopInfo.isRallyTroop()) {
                            attackTroops.add(troopInfo);
                        }
                    }
                }
                SurvivalBattleService.instance.startBattle(mapNode);
                SurvivalBattleService.instance.joinBattle(attackTroops, mapNode, watingAttackRemovedTroopIds);
                break;
            } else {
                SurvivalTroopService.instance.enterNode(firstTroopInfo, mapNode);
            }
        }
    }

    public boolean needWaitBattle(SurvivalWarTroop troopInfo, SurvivalMapNode mapNode) {
        if (mapNode.isInBattle()) {
            SurvivalBattle battle = WorldSurvivalBattleManager.getInstance(troopInfo.getWarId()).getBattleRead(mapNode.getBattleId());
            if (battle.getCurrentJoinedTroopIds().contains(troopInfo.getId())) {
                LoggerService.debug("ignore joined troop in needWaitBattle {} user {} node {}", troopInfo.getId(), troopInfo.getUserId(), mapNode.getId());
                return false;
            }
            boolean canJoin = false;
            if (troopInfo.getId() == battle.getFirstAttackerTroopId()) {
                canJoin = true;
            } else {
                boolean joined = false;
                for (BattleTroopData troopData : battle.getCurrentJoinedTroopDataList()) {
                    if (troopData.troopId < 0 && mapNode.isSurvivalMonster()) {
                        continue;
                    }
                    SurvivalWarTroop joinedTroop = SurvivalTroopService.instance.getTroopInfo(troopData.troopId);
                    if (troopData.troopId > 0 && joinedTroop == null) {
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
                    canJoin = !joined;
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

    public boolean isAttacking(SurvivalWarTroop troopInfo) {
        SurvivalMapNode mapNode = SurvivalMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
        return isEnemy(troopInfo, mapNode) ;
    }

    public void addBattleTechEffectValue(SurvivalUserInfo userInfo, Map<Integer, Integer> techEffects, TechEffectType type) {
        Integer value = SurvivalService.instance.getUserEffectValue(userInfo.getId(), type);
        GameUtility.add(techEffects, type.id(), value);
    }

    public List<Integer> getBattleEffects(long userId) {
        SurvivalUserInfo userInfo = SurvivalService.instance.findSurvivalUser(userId);
        Map<Integer, Integer> effects = new HashMap<Integer, Integer>();

        for (TechEffectType type : TechEffectType.titanSpecialEffectTypes) {
            addBattleTechEffectValue(userInfo, effects, type);
        }
        
        for (TechEffectType type : TechEffectType.battleEffectTypes) {
            addBattleTechEffectValue(userInfo, effects, type);
        }
        int attValue = SurvivalService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.battleAtt);
        for (TechEffectType type : TechEffectType.attTypes) {
            GameUtility.add(effects, type.id(), attValue);
        }
        int defValue = SurvivalService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.battleDef);
        for (TechEffectType type : TechEffectType.defTypes) {
            GameUtility.add(effects, type.id(), defValue);
        }
        int hpValue = SurvivalService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.battleHp);
        for (TechEffectType type : TechEffectType.hpTypes) {
            GameUtility.add(effects, type.id(), hpValue);
        }
        
        int titanAttValue = SurvivalService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.TitanAllAttack);
        for (TechEffectType type : TechEffectType.titanAttTypes) {
            GameUtility.add(effects, type.id(), titanAttValue);
        }
        int titanDefValue = SurvivalService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.TitanAllDefend);
        for (TechEffectType type : TechEffectType.titanDefTypes) {
            GameUtility.add(effects, type.id(), titanDefValue);
        }
        int titanHpValue = SurvivalService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.TitanAllHp);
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
        SurvivalUserInfo userInfo = SurvivalService.instance.findSurvivalUser(userId);
        List<Integer> list = this.getBattleEffects(userId);

        Map<Integer, Integer> effects = GameUtility.convertIntListToMap(list);
        int hpValue = SurvivalService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.battleAttackerHp);
        if (hpValue != 0) {
            for (TechEffectType type : TechEffectType.hpTypes) {
                GameUtility.add(effects, type.id(), hpValue);
            }
        }
        
        int attValue = SurvivalService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.battleAttackerAtt);
        if (attValue != 0) {
            for (TechEffectType type : TechEffectType.attTypes) {
                GameUtility.add(effects, type.id(), attValue);
            }
        }

        int defValue = SurvivalService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.battleAttackerDef);
        if (defValue != 0) {
            for (TechEffectType type : TechEffectType.defTypes) {
                GameUtility.add(effects, type.id(), attValue);
            }
        }
        
        return GameUtility.convertMapToIntList(effects);
    }

    public List<Integer> getDefenceSelfCityBattleEffects(long userId) {
        SurvivalUserInfo userInfo = SurvivalService.instance.findSurvivalUser(userId);
        List<Integer> list = this.getBattleEffects(userId);

        Map<Integer, Integer> effects = GameUtility.convertIntListToMap(list);
        int hpValue = SurvivalService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.battleDefenderHp);
        if (hpValue != 0) {
            for (TechEffectType type : TechEffectType.hpTypes) {
                GameUtility.add(effects, type.id(), hpValue);
            }
        }

        int attValue = SurvivalService.instance.getUserEffectValue(userInfo.getId(), TechEffectType.battleDefenderAtt);
        if (attValue != 0) {
            for (TechEffectType type : TechEffectType.attTypes) {
                GameUtility.add(effects, type.id(), attValue);
            }
        }

        for (TechEffectType effectType : new TechEffectType[] { TechEffectType.battleTowerSpellCD, TechEffectType.battleTowerSpellAttack,
                TechEffectType.battleCityDefence ,TechEffectType.tqtb,TechEffectType.weak,TechEffectType.defenceWeak}) {
            int value = SurvivalService.instance.getUserEffectValue(userInfo.getId(), effectType);
            if (value != 0) {
                GameUtility.add(effects, effectType.id(), value);
            }
        }
        
        return GameUtility.convertMapToIntList(effects);
    }

    public SurvivalBattleResult finishBattle(SurvivalBattle battle) {
        SurvivalBattleResult battleResult = SurvivalBattleResultService.instance.processBattle(battle);
        SurvivalBattleResultService.instance.processPvpResult(battleResult);
        SurvivalMapNode mapNode = SurvivalMapNodeManager.getInstance(battle.getWarId()).getMapNodeWrite(battle.getNodeId());
        // 防守方先处理，确定中立节点所属关系
        List<SurvivalWarTroop> troops = new ArrayList<SurvivalWarTroop>();
        Set<Long> joinAlliances = new HashSet<>();
        for (SurvivalWarTroop troopInfo : battleResult.troops) {
            if (battleResult.defenders.contains(troopInfo.getUserId())) {
                troops.add(troopInfo);
            }
        }
        for (SurvivalWarTroop troopInfo : battleResult.troops) {
            if (battleResult.attackers.contains(troopInfo.getUserId())) {
                troops.add(troopInfo);
            }
        }
        long beforeNodeAlliId = mapNode.getAllianceId();
        for (SurvivalWarTroop troopInfo : troops) {
            if (troopInfo.getSoldiers().isEmpty()) {
                SurvivalTroopService.instance.safeRemove(troopInfo);
            } else if (battleResult.retreatUserIds.contains(troopInfo.getUserId())) {
                SurvivalTroopService.instance.withdraw(troopInfo);
            } else {
                SurvivalUserInfo troopUserInfo = SurvivalService.instance.findSurvivalUser(troopInfo.getUserId());
                joinAlliances.add(troopUserInfo.getAllianceId());
                boolean isDefender = battleResult.defenders.contains(troopUserInfo.getId());
                boolean win = (isDefender && !battleResult.isAttackerWin) || (!isDefender && battleResult.isAttackerWin);
                if(win && !isDefender) {
                	mapNode.setAllianceId(troopUserInfo.getAllianceId());
                	SurvivalNodeService.instance.updateSurvialNode(mapNode, battleResult);
                }
                try {
                	if (!win) {
                        SurvivalTroopService.instance.withdraw(troopInfo);
                    } else {
                        SurvivalTroopService.instance.enterNode(troopInfo, mapNode);
                    }
                } catch (Exception e) {
                    LoggerService.debug("troop {} user {} enter node {} failed after battle {},exc:{}", troopInfo.getId(), troopInfo.getUserId(), mapNode.getId(), battle.getId(), e.getMessage());
                    SurvivalTroopService.instance.withdraw(troopInfo);
                }
            }
        }
        
        long afterNodeAlliId =  mapNode.getAllianceId();
        if(beforeNodeAlliId != afterNodeAlliId) {//据点易主
        	List<SurvivalWarBuff> buffs = SurvivalBuffService.instance.findBuffs(mapNode.getWarId(), mapNode.getId());
        	for(SurvivalWarBuff buff : buffs) {
        		SurvivalBuffService.instance.deleteBuff(buff, true);
        	}
        }
        for (long aid : joinAlliances) {
            SurvivalAllianceBattleNode alliance = SurvivalAllianceBattleNodeManager.getInstance().getAllianceWrite(aid);
            if (alliance != null) {
                alliance.removeBattleNode(mapNode.getId(), mapNode.getWarId());
                alliance.update();
            }
        }
        if (battle.isQuickFight()) {
            SurvivalBattleResultService.instance.sendQuickFightResult(battle.getFirstAttackerTroopId(), mapNode, battleResult.isAttackerWin);
        }
        SurvivalWarReplayService.instance.logBattleNode(mapNode, battle, battleResult);
        SurvivalBattleService.instance.startWaitingAttack(mapNode, battle.getId());
        return battleResult;
    }

    // boss现在正在节点上,并且当前的boss战是有效的
    public boolean hasValidBossAttacking(SurvivalMapNode mapNode) {
        boolean ret = false;
        return ret;

    }

    public void checkBattleIsFailed(SurvivalMapNode mapNode) {
        if (mapNode.isInBattle()) {
            SurvivalBattle battle = WorldSurvivalBattleManager.getInstance(mapNode.getWarId()).getBattleRead(mapNode.getBattleId());
            if (battle == null || Time.nowLong() - battle.getFinishTime() > 60000 + battle.getCurrentJoinedTroopDataList().size() * 3000) {
                LoggerService.error("found failed battle , id {}, node {}", new Object[] { mapNode.getBattleId(), mapNode.getUserId() });
                failBattle(mapNode.getId(), mapNode.getWarId());
            }
        }
    }

    public void failBattle(long nodeId, long warId) {
        SurvivalMapNode mapNode = SurvivalMapNodeManager.getInstance(warId).getMapNodeWrite(nodeId);
        SurvivalBattle battle = WorldSurvivalBattleManager.getInstance(mapNode.getWarId()).getBattleWrite(mapNode.getBattleId());
        if (battle != null) {
            battle.delete();
        }
        mapNode.setInBattle(false);
        mapNode.update();
        Map<Long, Long> troops = new HashMap<Long, Long>(mapNode.getMarchingTroops());
        for (long troopId : troops.keySet()) {
            SurvivalWarTroop troopInfo = SurvivalTroopService.instance.getTroopInfo(troopId);
            if (troopInfo != null) {
                try {
                	if(troopInfo.getItemGids() != null && troopInfo.getItemGids().size() > 0) {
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
                    	SurvivalTroopService.instance.update(troopInfo);
                    }
                    SurvivalTroopService.instance.withdraw(troopInfo);
                    LoggerService.debug("fail withdraw Troop user:{},itemGids:{},troopId:{}",troopInfo.getUserId(),troopInfo.getItemGids(),troopId);
                } catch (Exception e2) {
                    SurvivalTroopService.instance.safeRemove(troopInfo);
                    LoggerService.error("withdraw failed after battle finished failed, troop id " + troopInfo.getId() + ", user " + troopInfo.getUserId(), e2);
                }
            } else {
                SurvivalMapNodeTroopManager.removeMarchingTroop(nodeId, mapNode.getWarId(), troopId);
            }
        }
        troops = new HashMap<Long, Long>(mapNode.getDefendTroops());
        for (long troopId : troops.keySet()) {
            SurvivalWarTroop troopInfo = SurvivalTroopService.instance.getTroopInfo(troopId);
            if (troopInfo != null) {
                try {
                    SurvivalTroopService.instance.enterNode(troopInfo, mapNode);
                } catch (Exception e2) {
                    SurvivalTroopService.instance.safeRemove(troopInfo);
                    LoggerService.error("enter node failed after battle finished failed, troop id " + troopInfo.getId() + ", user " + troopInfo.getUserId(), e2);
                }
            } else {
                SurvivalMapNodeTroopManager.removeDefendingTroop(nodeId, mapNode.getWarId(), troopId);
            }
        }
    }

    public List<Integer> getFighterBattleInfoFromBattleResult(SurvivalBattleResult result, long userId) {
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

    public List<Integer> getTitanSkinInfoFromBattleResult(SurvivalBattleResult result, long userId) {
        if (result.battle != null && result.battle.getFinalBattleData() != null) {
            BattleData data = result.battle.getFinalBattleData();

            for (BattleTroopData t : data.marchingTroops) {
                if (t.userView != null && t.userView.id == userId && t.userView.titanSkinInfo != null) {
                    return Lists.newArrayList(t.userView.titanSkinInfo);
                }
            }
            for (BattleTroopData t : data.enteringTroops) {
                if (t.userView != null && t.userView.id == userId && t.userView.titanSkinInfo != null) {
                    return Lists.newArrayList(t.userView.titanSkinInfo);
                }
            }
            for (BattleTroopData t : data.joinedTroopDataList) {
                if (t.userView != null && t.userView.id == userId && t.userView.titanSkinInfo != null) {
                    return Lists.newArrayList(t.userView.titanSkinInfo);
                }
            }
        }
        return new ArrayList<Integer>();
    }

    public List<Integer> getTitanBattleInfoFromBattleResult(SurvivalBattleResult result, long userId) {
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

    public List<Integer> getBattleTechsFromBattleResult(SurvivalBattleResult result, long userId) {
        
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

    private CityBattleRole getCityBattleRole(SurvivalMapNode mapNode, long troopUserId) {
    	if (isEnemy(troopUserId, mapNode)) {
            return CityBattleRole.attacker;
        } else {
            return CityBattleRole.none;
        }
    }
    
    public Map<Long, List<Integer>> getBattleItemGidsFromBattleResult(SurvivalBattleResult result) {
    	Map<Long, List<Integer>> battleItemGids = Maps.newHashMap();
        if (result.battle != null && result.battle.getFinalBattleData() != null) {
            BattleData data = result.battle.getFinalBattleData();

            for (BattleTroopData t : data.marchingTroops) {
                if (t.userView != null && t.userView.survivalItems != null && t.userView.survivalItems.size() > 0) {
                	battleItemGids.put(t.userId, t.userView.survivalItems);
                }
            }
            for (BattleTroopData t : data.enteringTroops) {
            	if (t.userView != null && t.userView.survivalItems != null && t.userView.survivalItems.size() > 0) {
            		battleItemGids.put(t.userId, t.userView.survivalItems);
                }
            }
            for (BattleTroopData t : data.joinedTroopDataList) {
            	if (t.userView != null  && t.userView.survivalItems != null && t.userView.survivalItems.size() > 0) {
            		battleItemGids.put(t.userId, t.userView.survivalItems);
                }
            }
        }
        return battleItemGids;
    }
    
    public Map<Long, List<Integer>> getBattleNodeBuffsFromBattleResult(SurvivalBattleResult result) {
    	Map<Long, List<Integer>> survivalNodeBuffs = Maps.newHashMap();
        if (result.battle != null && result.battle.getFinalBattleData() != null) {
            BattleData data = result.battle.getFinalBattleData();

            for (BattleTroopData t : data.marchingTroops) {
                if (t.userView != null && t.userView.survivalNodeBuffs != null && t.userView.survivalNodeBuffs.size() > 0) {
                	survivalNodeBuffs.put(t.userId, t.userView.survivalNodeBuffs);
                }
            }
            for (BattleTroopData t : data.enteringTroops) {
            	if (t.userView != null && t.userView.survivalNodeBuffs != null && t.userView.survivalNodeBuffs.size() > 0) {
            		survivalNodeBuffs.put(t.userId, t.userView.survivalNodeBuffs);
                }
            }
            for (BattleTroopData t : data.joinedTroopDataList) {
            	if (t.userView != null  && t.userView.survivalNodeBuffs != null && t.userView.survivalNodeBuffs.size() > 0) {
            		survivalNodeBuffs.put(t.userId, t.userView.survivalNodeBuffs);
                }
            }
        }
        return survivalNodeBuffs;
    }

}
