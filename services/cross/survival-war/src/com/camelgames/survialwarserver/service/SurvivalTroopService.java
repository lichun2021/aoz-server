package com.camelgames.survialwarserver.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.MarchTimeType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.mail.ReinforceUser;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarConstantConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarItemConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarNodeLevelConfig;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWSyncReturnItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTroop;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalUserInfo;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarFlagUser;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.survialwarserver.GameStorageManager;
import com.camelgames.survialwarserver.bean.SurvivalWarArmy;
import com.camelgames.survialwarserver.bean.SurvivalWarBuff;
import com.camelgames.survialwarserver.bean.SurvivalWarFighter;
import com.camelgames.survialwarserver.bean.SurvivalWarTitan;
import com.camelgames.survialwarserver.bean.SurvivalWarTroop;
import com.camelgames.survialwarserver.rpc.RequestContext;
import com.camelgames.survialwarserver.rpc.SurvivalCommonResponse;
import com.camelgames.survialwarserver.schedule.SurvivalFinishMarchEvent;
import com.camelgames.survialwarserver.schedule.SurvivalScheduleEvent;
import com.camelgames.survialwarserver.schedule.SurvivalScheduleEventManager;
import com.camelgames.survialwarserver.service.battle.SurvivalBattleService;
import com.camelgames.survialwarserver.world.SurvivalAllianceBattleManager;
import com.camelgames.survialwarserver.world.SurvivalBattle;
import com.camelgames.survialwarserver.world.SurvivalMapNode;
import com.camelgames.survialwarserver.world.SurvivalMapNodeManager;
import com.camelgames.survialwarserver.world.SurvivalMapNodeTroopManager;
import com.camelgames.survialwarserver.world.SurvivalMarchingTroop;
import com.camelgames.survialwarserver.world.SurvivalMarchingTroopManager;
import com.camelgames.survialwarserver.world.SurvivalTowerManager;
import com.camelgames.survialwarserver.world.WorldSurvivalAlliance;
import com.camelgames.survialwarserver.world.WorldSurvivalAllianceManager;
import com.camelgames.survialwarserver.world.WorldSurvivalBattleManager;
import com.camelgames.survialwarserver.world.WorldSurvivalMapManager;
import com.camelgames.survialwarserver.world.WorldSurvivalMessageManager;
import com.camelgames.survialwarserver.world.WorldSurvivalUser;
import com.camelgames.survialwarserver.world.WorldSurvivalUserManager;
import com.camelgames.survialwarserver.world.WorldSurvivalWar;
import com.camelgames.survialwarserver.world.WorldSurvivalWarManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class SurvivalTroopService {

    public static SurvivalTroopService instance;

    public GameStorageManager storageManager;

    public SurvivalTroopService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public List<SurvivalWarTroop> getTroopInfoListByWarId(long warId) {
        return this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from " + SurvivalWarTroop.EntryName + " where war_id=" + warId + " order by to_node asc, id asc",
                SurvivalWarTroop.class, new Object[] {});
    }

    public List<SurvivalWarTroop> getTroopInfoList(long userId) {
        List<SurvivalWarTroop> ret = Lists.newArrayList();
        if (userId != UserInfo.NPC_USER && userId > 0) {
            WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserRead(userId);
            List<SurvivalWarTroop> troops = storageManager.query(SurvivalWarTroop.class, userId);
            for (SurvivalWarTroop troop : troops) {
                if (troop.getWarId() == user.getJoinWarId()) {
                    ret.add(troop);
                }
            }
        }
        return ret;
    }

    public Map<Long, ReinforceUser> getReinforceUserViewList(long nodeId, long warId) {
    	Map<Long, ReinforceUser> reinforceUser = Maps.newHashMap();
        for (SurvivalWarTroop troop : SurvivalTroopService.instance.getDefendTroopList(nodeId, warId)) {
            ReinforceUser tempUser = new ReinforceUser();
            WorldSurvivalUser worldUser = WorldSurvivalUserManager.getInstance().getUserRead(troop.getUserId());
            tempUser.setUserId(worldUser.getId());
            tempUser.setName(worldUser.getName());
            tempUser.setLevel(worldUser.getUserLevel());
            tempUser.setCustomIcon(worldUser.getCustomIcon());
            tempUser.setSystemIcon(worldUser.getSystemIcon());
            tempUser.setSoliders(troop.getSoldiers());
            // TODO
            List<Integer> badgeBuffs = Lists.newArrayList();
            tempUser.setBadgeBuffs(badgeBuffs);
            tempUser.setFullData(1);
            tempUser.setCityLevel(worldUser.getCityLevel());
            reinforceUser.put(worldUser.getId(), tempUser);
        }
        return reinforceUser;
    }

    public List<SurvivalWarTroop> getDefendTroopList(long nodeId, long warId) {
        SurvivalMapNode node = SurvivalMapNodeManager.getInstance(warId).getMapNodeRead(nodeId);
        List<SurvivalWarTroop> ret = new ArrayList<SurvivalWarTroop>();
        for (Entry<Long, Long> entry : node.getDefendTroops().entrySet()) {
            SurvivalWarTroop troop = SurvivalTroopService.instance.getTroopInfo(entry.getKey());
            if (troop != null) {
                ret.add(troop);
            } else {
                LoggerService.error("not found defend troop {] {} in {}", entry.getValue(), entry.getKey(), nodeId);
                SurvivalMapNodeTroopManager.removeDefendingTroop(node.getId(), node.getWarId(), entry.getKey());
            }
        }
        return ret;
    }

    public List<SurvivalWarTroop> getMarchingTroopList(long nodeId, long warId) {
        SurvivalMapNode node = SurvivalMapNodeManager.getInstance(warId).getMapNodeRead(nodeId);
        List<SurvivalWarTroop> ret = new ArrayList<SurvivalWarTroop>();
        for (Entry<Long, Long> entry : node.getMarchingTroops().entrySet()) {
            SurvivalWarTroop troop = SurvivalTroopService.instance.getTroopInfo(entry.getKey());
            if (troop != null) {
                ret.add(troop);
            } else {
                LoggerService.error("not found marching troop {] {} in {}", entry.getValue(), entry.getKey(), nodeId);
                SurvivalMapNodeTroopManager.removeMarchingTroop(node.getId(), node.getWarId(), entry.getKey());
            }
        }
        return ret;
    }

    public SurvivalWarTroop getTroopInfo(long troopId) {
        SurvivalWarTroop troop = storageManager.get(SurvivalWarTroop.class, troopId);
//        if (troop == null) {
//            StackTraceElement[] stackTraceElements = Thread.currentThread().getStackTrace();
//            LoggerService.debug("troop not found {} {} ", troopId, Lists.newArrayList(stackTraceElements[0], stackTraceElements[1], stackTraceElements[2], stackTraceElements[3],
//                    stackTraceElements[4]));
//        }
        return troop;
    }

    public List<SurvivalWarTroop> getReinforceTroops(long uid) {
        List<SurvivalWarTroop> list = getTroopInfoList(uid);
        List<SurvivalWarTroop> result = new ArrayList<SurvivalWarTroop>();
        for (SurvivalWarTroop t : list) {
            if (t.getMarchType() == MarchType.reinforce) {
                result.add(t);
            }
        }

        return result;
    }

    public void delete(SurvivalWarTroop troopInfo) {
        StackTraceElement[] traceElements = new RuntimeException().getStackTrace();
        List<StackTraceElement> traceLogs = Stream.of(traceElements).skip(1).limit(10).collect(Collectors.toList());
        String contextName = RequestContext.getCurrentContextName();
        LoggerService.debug("context {} remove troopInfo {}, user {}, when {}", contextName, troopInfo.getId(), troopInfo.getUserId(), traceLogs);
        storageManager.delete(troopInfo);
        SurvivalCommonResponse.addDeleteView(troopInfo.getUserId(), ViewTroop.class, troopInfo.getId());
    }

    public void update(SurvivalWarTroop troopInfo) {
        storageManager.update(troopInfo);
        SurvivalCommonResponse.addUpdateView(troopInfo.getUserId(), SurvivalViewService.instance.createTroopView(troopInfo));
        if (troopInfo.getStatus() == TroopStatus.marching) {
             SurvivalWarReplayService.instance.logInitTroop(troopInfo);
        }
    }

    public void create(SurvivalWarTroop troopInfo) {
        troopInfo.setReplayUUID(UUID.randomUUID().toString().replaceAll("-", ""));
        storageManager.create(troopInfo);
        SurvivalCommonResponse.addCreateView(troopInfo.getUserId(), SurvivalViewService.instance.createTroopView(troopInfo));
    }

    public int getMarchTime(SurvivalWarTroop troopInfo, SurvivalMapNode fromNode, SurvivalMapNode targetNode) {
        double distance = SurvivalMapNode.distance(fromNode, targetNode);
//        Segment segment = SurvivalMapNode.getSegment(fromNode, targetNode);
//        float pveMarchRate = 0f;
//        if (troopInfo.getMarchType() == MarchType.attackSurvivalMonster || targetNode.isSurvivalMonster()) {
//            pveMarchRate = troopInfo.getMarchPveRate();
//        }
//        int marchTime = (int) ((Math.ceil((10 + distance  / troopInfo.getMarchSpeed() / (GlobalConf.instance.getBlacklandSpeedRate() * troopInfo
//                .getMarchSpeed())))) * Time.Second);
        //行军速度全局系数，X,Y, 行军秒数=(距离^X)*Y ，所有人相同距离行军时间一样
        List<Double> marchTimeConf = ConfigManager.getInstance().getSurvivalWarConstantConf().getMarchTime();
        double x = marchTimeConf.get(0);
        double y = marchTimeConf.get(1);
        
        int marchTime = (int)(Math.pow(distance, x) * y) * 1000;
        LoggerService.debug("userId {} troop {} marchTime {} distance {}  ", troopInfo.getUserId(), troopInfo.getId(), marchTime, distance);

//        marchTime = (int) (ConfigManager.getInstance().getSurvivalWarConstantConf().getSurvivalWarBaseSpeedModifier() * marchTime);
        return marchTime;
    }

    public void startTroop(SurvivalWarTroop troopInfo) {
        SurvivalMarchingTroop marchingTroop = SurvivalMarchingTroopManager.getInstance(troopInfo.getWarId()).getTroopWrite(troopInfo.getId());
        boolean create = marchingTroop == null;
        if (create) {
            marchingTroop = new SurvivalMarchingTroop(troopInfo.getId(), troopInfo.getWarId());
        } else if (marchingTroop.isDeleted()) {
            marchingTroop.recreate();
        }

        marchingTroop.setEndMarchTime(troopInfo.getEndMarchTime());
        marchingTroop.setFrom(troopInfo.getFromNodeId());
        marchingTroop.setUserId(troopInfo.getUserId());
        marchingTroop.setMarchTime(troopInfo.getMarchTime());
        marchingTroop.setTo(troopInfo.getToNodeId());
        marchingTroop.setMarchType(troopInfo.getMarchType());
        marchingTroop.setFormationData(troopInfo.getFormationData());
        marchingTroop.setWithdrawing(SurvivalTroopService.instance.isWithdraw(troopInfo));
        marchingTroop.genBlacklandIntersection();
        marchingTroop.setLastSpeedUpTime(0);
        marchingTroop.setSpeedUpCount(0);
        marchingTroop.setItemGids(troopInfo.getItemGids());
        if (create) {
            marchingTroop.create();
        } else {
            marchingTroop.update();
        }
        addMarchingTroopInNode(marchingTroop);
        LoggerService.debug("troopInfo.getTimeLeft()=" + troopInfo.getTimeLeft());
        if (troopInfo.getTimeLeft() > 0) {
            SurvivalScheduleEventManager.instance.submit(new SurvivalFinishMarchEvent(troopInfo.getUserId(), troopInfo.getId(), troopInfo.getToNodeId(), troopInfo.getTimeLeft(),
                    troopInfo.getWarId(), marchingTroop.isWithdrawing()));
        } else {
            new SurvivalFinishMarchEvent(troopInfo.getUserId(), troopInfo.getId(), troopInfo.getToNodeId(), troopInfo.getTimeLeft(), troopInfo.getWarId(), marchingTroop.isWithdrawing()).exec();
        }
    }

    public SurvivalWarTroop startMarch(SurvivalUserInfo userInfo, Map<Integer, Integer> soldiers, Long fighterId, long targetNodeId, MarchType marchType, Map<Integer, Integer> resource, float marchSpeed,
            float marchPveRate, int power, int troopPowerLimit,List<Integer> itemGids) {
        if (marchType == MarchType.spy) {
            soldiers = null;
        }
        SurvivalWarArmy army = SurvivalArmyService.instance.getUserArmy(userInfo.getId());
        if(army == null) {
        	LoggerService.error("SurvivalWarArmy is null userId :{}",userInfo.getId());
        }
        SurvivalWarTroop troopInfo = SurvivalArmyService.instance.createTroop(userInfo, soldiers, fighterId, marchSpeed, marchPveRate, power, troopPowerLimit,itemGids);
        return startMarch(troopInfo, army.getNodeId(), targetNodeId, marchType, resource);
    }

    public SurvivalWarTroop startMarch(SurvivalWarTroop troopInfo, long fromNodeId, long targetNodeId, MarchType marchType, Map<Integer, Integer> resource) {
        return startMarch(troopInfo, fromNodeId, targetNodeId, marchType, resource, MarchTimeType.Calc);
    }

    public SurvivalWarTroop startMarch(SurvivalWarTroop troopInfo, long fromNodeId, long targetNodeId, MarchType marchType, Map<Integer, Integer> resource, MarchTimeType marchTimeType) {
        SurvivalMapNode fromNode = SurvivalMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeWrite(fromNodeId); // 锁起始点
        SurvivalMapNode targetNode = SurvivalMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(targetNodeId);
        int marchTime = 0;
        if (marchTimeType == MarchTimeType.Calc) {
            marchTime = getMarchTime(troopInfo, fromNode, targetNode);
        } else if (marchTimeType == MarchTimeType.Second_3) {
            marchTime = 3000;
        } else if (marchTimeType == MarchTimeType.Now) {
            marchTime = 2000;
        }

        troopInfo.setFromNodeId(fromNode.getId());
        troopInfo.setToNodeId(targetNodeId);
        troopInfo.setMarchType(marchType);
        troopInfo.setStartMarchTime(Time.nowLong());

        if (marchTimeType == MarchTimeType.Calc) {
            troopInfo.setEndMarchTime((troopInfo.getStartMarchTime() + (long) (marchTime * (1 - troopInfo.getStartPosition()))));
        } else if (marchTimeType == MarchTimeType.Second_3) {
            troopInfo.setEndMarchTime(troopInfo.getStartMarchTime() + (long) marchTime);
        }
        troopInfo.setResources(resource);
        troopInfo.setMarchTime(marchTime);
        this.update(troopInfo);
        SurvivalTroopService.instance.setTroopStatus(troopInfo, TroopStatus.marching);
        startTroop(troopInfo);
        return troopInfo;
    }

    public void checkTroopSoldierCountLimit(long userId, List<Integer> soldiers, Integer maxSoliderNum) {
    	if (soldiers == null || maxSoliderNum == null)
            return;
        Map<Integer, Integer> map = GameUtility.convertIntListToMap(soldiers);
        int total = 0;
        for (Entry<Integer, Integer> entry : map.entrySet()) {
            if (!GlobalType.isTitan(entry.getKey()) && !GlobalType.isFighter(entry.getKey()) && !GlobalType.isZombieSolider(entry.getKey())) {
                total += entry.getValue()*WarriorConfManager.getInstance().getWarriorPopulation(entry.getKey());
            }
        }
    	maxSoliderNum = (int) Math.ceil(maxSoliderNum * (1 + SurvivalBuffService.instance.getTroopSoldierLimitPercent(userId) / ConstantConfig.base_percent_value));
        LoggerService.debug("checkTroopSoldierCountLimit userId :{},buffAdd :{}",userId,SurvivalBuffService.instance.getTroopSoldierLimitPercent(userId) / ConstantConfig.base_percent_value);
        Assertion.isTrue(total <= maxSoliderNum, RPCErrorType.ErrorTroopSoliderLimit, "user %d troop solider limit ,max %d, current %d", userId, maxSoliderNum, total);
    }

    public SurvivalWarTroop startAttackMarch(SurvivalUserInfo user, List<Integer> list, Long fighterId, long targetNodeId, float marchSpeed, float marchPveRate, int power, int troopPowerLimit,List<Integer> itemGids) {
        SurvivalWarArmy army = SurvivalArmyService.instance.getUserArmy(user.getId());
        if(army == null) {
        	LoggerService.error("SurvivalWarArmy is null userId :{}",user.getId());
        }
        Map<Integer, Integer> soldiers = GameUtility.convertIntListToMap(list);
        SurvivalMapNode targetNode = SurvivalMapNodeManager.getInstance(army.getWarId()).getMapNodeRead(targetNodeId);

        return startMarch(user, soldiers, fighterId, targetNode.getId(), MarchType.attack, null, marchSpeed, marchPveRate, power, troopPowerLimit,itemGids);
    }
    
    public void startReinforceMartch(SurvivalUserInfo user, List<Integer> list, Long fighterId, long targetNodeId, float marchSpeed, float marchPveRate, int power, int troopPowerLimit,List<Integer> itemGids) {
    	 SurvivalWarArmy army = SurvivalArmyService.instance.getUserArmy(user.getId());
         if(army == null) {
         	LoggerService.error("SurvivalWarArmy is null userId :{}",user.getId());
         }
         Map<Integer, Integer> soldiers = GameUtility.convertIntListToMap(list);
         SurvivalMapNode targetNode = SurvivalMapNodeManager.getInstance(army.getWarId()).getMapNodeRead(targetNodeId);
         
         Assertion.isFalse(targetNode.getMarchingTroops().values().contains(user.getId()), RPCErrorType.ErrorDataError, "userId:%d warId:%d nodeId:%d exist march troop", user.getId(), targetNode
               .getWarId(), targetNode.getId());
	     if (SurvivalBattleService.instance.isEnemy(targetNode.getUserId(), user.getId())) {
	    	throw RPCExceptions.error(RPCErrorType.ErrorDataError);
	     }
         WorldSurvivalAlliance targetNodeAlliance = WorldSurvivalAllianceManager.getInstance().getMapNodeAlliance(targetNode);
         if (targetNodeAlliance != null) {
         }

         startMarch(user, soldiers, fighterId, targetNode.getId(), MarchType.reinforce, null, marchSpeed, marchPveRate, power, troopPowerLimit,itemGids);
  }
    

    public void safeRemove(SurvivalWarTroop troopInfo) {
        SurvivalArmyService.instance.returnTroopSoldiers(troopInfo);
        if(troopInfo.getItemGids() != null && troopInfo.getItemGids().size() > 0) {
        	returnTroopItem(troopInfo);
        	LoggerService.debug("safeRemove returnItem user:{},item:{}",troopInfo.getUserId(),troopInfo.getItemGids());
        }
        removeTroopInfo(troopInfo);
        SurvivalTitanService.instance.titanBack(troopInfo.getUserId(), troopInfo.getId());
        SurvivalFighterService.instance.FighterBackFromTroop(troopInfo.getUserId(), troopInfo.getId());
        SurvivalArmyService.instance.updateViewSWUserData(troopInfo.getUserId());
    }

    public void withdraw(SurvivalWarTroop troopInfo, MarchTimeType marchTimeType) {
        if (isWithdraw(troopInfo)) {
            if (troopInfo.getEndMarchTime() < Time.nowLong()) {
                LoggerService.error("found withdraw arrived troop withdraw again, {} {}", troopInfo.getUserId(), troopInfo.getId());
                safeRemove(troopInfo);
            } else {
                LoggerService.error("found withdraw not arrived troop withdraw again, {} {}", troopInfo.getUserId(), troopInfo.getId());
            }
            return;
        }
        SurvivalMapNodeManager.getInstance(troopInfo.getWarId()).lockNode(troopInfo.getToNodeId()); // 锁起始点

        SurvivalMapNode toNode = SurvivalMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
        SurvivalMapNode fromNode = SurvivalMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getFromNodeId());
        SurvivalUserInfo user = SurvivalService.instance.findSurvivalUser(troopInfo.getUserId());
        if(troopInfo.getItemGids() != null && troopInfo.getItemGids().size() > 0) {
        	returnTroopItem(troopInfo);
        	LoggerService.debug("withdraw returnItem user:{},item:{}",troopInfo.getUserId(),troopInfo.getItemGids());
        	troopInfo.setItemGids(Lists.newArrayList());
        	SurvivalTroopService.instance.update(troopInfo);
        }


        WorldSurvivalWar worldSurvivalWar = WorldSurvivalWarManager.getInstance().getWarRead(troopInfo.getWarId());
        long selfBaseNodeId = worldSurvivalWar.getAllianceBaseNodeId(user.getAllianceId());
        boolean isToSelfBase = troopInfo.getToNodeId() == selfBaseNodeId;
        boolean sameNode = troopInfo.getToNodeId() == troopInfo.getFromNodeId();
        if (isToSelfBase || sameNode) {
            safeRemove(troopInfo);
        } else {
            fromNode = SurvivalMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(selfBaseNodeId);
            float currentPosition = troopInfo.getCurrentPosition();
            LoggerService.debug("troopid {} userId {} startTime {} endTime {} nowTime {} currentPosition{}", troopInfo.getId(), troopInfo.getUserId(), troopInfo.getStartMarchTime(), troopInfo.getEndMarchTime(), Time.nowLong(), troopInfo.getCurrentPosition());
            troopInfo.setStartPosition(1 - currentPosition);
            update(troopInfo);
            removeDefencingTroopInNode(troopInfo);
            removeMarchingTroop(troopInfo);
            removeWaitingAttackTroopInNode(troopInfo);

            startMarch(troopInfo, toNode.getId(), fromNode.getId(), troopInfo.getMarchType(), troopInfo.getResources(), marchTimeType);
        }
    }

    public void withdraw(SurvivalWarTroop troopInfo) {
        withdraw(troopInfo, MarchTimeType.Calc);
    }

    public List<SurvivalMapNode> getTroopMapNodes(SurvivalWarTroop troopInfo) {
        long[] nodeIds = new long[] { troopInfo.getFromNodeId(), troopInfo.getToNodeId() };
        Arrays.sort(nodeIds);
        List<SurvivalMapNode> nodes = new ArrayList<SurvivalMapNode>();
        for (long nodeId : nodeIds) {
            nodes.add(SurvivalMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(nodeId));
        }
        return nodes;
    }

    private void removeTroopInfo(SurvivalWarTroop troopInfo) {
        removeMarchingTroop(troopInfo);
        removeWaitingAttackTroopInNode(troopInfo);
        removeDefencingTroopInNode(troopInfo);
        delete(troopInfo);
    }

    public void removeDefencingTroopInNode(SurvivalWarTroop troopInfo) {
        List<SurvivalMapNode> nodes = getTroopMapNodes(troopInfo);
        for (SurvivalMapNode node : nodes) {
            if (node.getDefendTroops().containsKey(troopInfo.getId())) {
                SurvivalTowerManager.instance.beforeRemoveDefenceTroop(node, troopInfo);
                SurvivalMapNodeTroopManager.removeDefendingTroop(node.getId(), troopInfo.getWarId(), troopInfo.getId());
                SurvivalTowerManager.instance.afterRemoveDefenceTroop(node, troopInfo);
                if (node.getUserId() == UserInfo.NO_USER) {
                    SurvivalAllianceBattleManager.getInstance(troopInfo.getWarId()).removeAllianceBattleWithDefendingTroop(troopInfo, node);

                    for (long troopId : node.getMarchingTroops().keySet()) {
                        SurvivalWarTroop t = SurvivalTroopService.instance.getTroopInfo(troopId);
                        if (t != null && t.getWarId() == troopInfo.getWarId()) {
                            SurvivalAllianceBattleManager.getInstance(troopInfo.getWarId()).add(t);
                        }
                    }
                }
                SurvivalAllianceBattleManager.getInstance(troopInfo.getWarId()).delete(troopInfo);
                resortDefendsTroops(node);
                if (node.getId() == troopInfo.getFromNodeId()) {
                    LoggerService.debug("troop id {} user {} found in from node {} defending troops", troopInfo.getId(), troopInfo.getUserId(), node.getId());
                }
            }
        }
    }

    public void resortDefendsTroops(SurvivalMapNode node) {
        if (!node.getDefendTroops().isEmpty()) {
            long maxRallyCountTroop = 0;
            int maxCount = 0;
            Map<Long, Long> troops = node.getDefendTroops();
            for (long troopId : troops.keySet()) {
                long userId = troops.get(troopId);
                int count = SurvivalService.instance.getMaxRallySoldierCount(userId);
                if (maxCount < count) {
                    maxCount = count;
                    maxRallyCountTroop = troopId;
                }
            }
            SurvivalMapNodeTroopManager.setFirstDefendTroop(node.getId(), node.getWarId(), maxRallyCountTroop);
        }
    }

    public void addDefencingTroopInNode(SurvivalWarTroop troopInfo) {
        removeMarchingTroop(troopInfo);
        removeWaitingAttackTroopInNode(troopInfo);
        SurvivalMapNode node = SurvivalMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
        SurvivalTowerManager.instance.beforeAddDefenceTroop(node, troopInfo);
        SurvivalMapNodeTroopManager.addDefendingTroop(node.getId(), node.getWarId(), troopInfo.getId(), troopInfo.getUserId());
        SurvivalTowerManager.instance.afterAddDefenceTroop(node, troopInfo);
        SurvivalAllianceBattleManager.getInstance(troopInfo.getWarId()).add(troopInfo);
    }

    public void removeWaitingAttackTroopInNode(SurvivalWarTroop troopInfo) {
        List<SurvivalMapNode> nodes = getTroopMapNodes(troopInfo);
        for (SurvivalMapNode node : nodes) {
            if (node.getWaitingAttackTroops().containsKey(troopInfo.getId())) {
                SurvivalMapNodeTroopManager.removeWaitingAttackTroop(node.getId(), node.getWarId(), troopInfo.getId(), null);
                SurvivalAllianceBattleManager.getInstance(troopInfo.getWarId()).delete(troopInfo);
                if (node.getId() == troopInfo.getFromNodeId()) {
                    LoggerService.debug("troop id {} user {} warId {} found in from node {} attacking troops", troopInfo.getId(), troopInfo.getUserId(), troopInfo.getWarId(), node.getId());
                }
            }
        }
    }

    public void addWaitingAttackTroopInNode(SurvivalWarTroop troopInfo) {
        SurvivalMapNodeTroopManager.addWaitingAttackTroop(troopInfo.getToNodeId(), troopInfo.getWarId(), troopInfo.getId(), troopInfo.getUserId());
        SurvivalAllianceBattleManager.getInstance(troopInfo.getWarId()).add(troopInfo);
    }

    public void addMarchingTroopInNode(SurvivalMarchingTroop troop) {
        SurvivalMapNode toNode = SurvivalMapNodeManager.getInstance(troop.getWarId()).getMapNodeRead(troop.getTo());
        SurvivalWarTroop troopInfo = this.getTroopInfo(troop.getId());
        if (toNode.isInBattle()) {
            // to node 没锁有可能有脏数据
            SurvivalBattle battle = WorldSurvivalBattleManager.getInstance(toNode.getWarId()).getBattleRead(toNode.getBattleId());
            if (battle != null && !SurvivalBattleService.instance.needWaitBattle(troopInfo, toNode)) {
                SurvivalBattleService.instance.addMarchingArmyToBattleWatcher(toNode, troop.getId(), true);
            }
        }
        SurvivalTowerManager.instance.addMarchingTroop(toNode, troopInfo);
        SurvivalMapNodeTroopManager.addMarchingTroop(troop.getTo(), troopInfo.getWarId(), troop.getId(), troop.getUserId());
        SurvivalAllianceBattleManager.getInstance(troopInfo.getWarId()).add(troopInfo);
    }

    public void removeMarchingTroop(SurvivalWarTroop troopInfo) {
        SurvivalMarchingTroop troop = SurvivalMarchingTroopManager.getInstance(troopInfo.getWarId()).getTroopWrite(troopInfo.getId());
        if (troop != null) {
            troop.delete();
            List<SurvivalMapNode> nodes = getTroopMapNodes(troopInfo);
            for (SurvivalMapNode node : nodes) {
                if (node.getMarchingTroops().containsKey(troopInfo.getId())) {
                    SurvivalTowerManager.instance.removeMarchingTroop(node, troopInfo);
                    SurvivalMapNodeTroopManager.removeMarchingTroop(node.getId(), troopInfo.getWarId(), troopInfo.getId());
                    if (node.isInBattle()) {
                        if (troopInfo.getStatus() == TroopStatus.marching) {
                            SurvivalBattleService.instance.removeMarchingArmyToBattle(node, troop);
                        }
                    }

                    SurvivalAllianceBattleManager.getInstance(troopInfo.getWarId()).delete(troopInfo);

                    if (node.getId() == troopInfo.getFromNodeId()) {
                        LoggerService.debug("troop id {} user {} warId {} found in from node {} marching troops", troopInfo.getId(), troopInfo.getUserId(), troopInfo.getWarId(), node.getId());
                    }
                }
            }
        }
    }

    public void arriveNode(SurvivalWarTroop troopInfo) {
        SurvivalUserInfo troopUser = SurvivalService.instance.findSurvivalUser(troopInfo.getUserId());
        SurvivalMapNode mapNode = SurvivalMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeWrite(troopInfo.getToNodeId());
        SurvivalTroopService.instance.setTroopStatus(troopInfo, TroopStatus.stay);

        boolean isEnemy = SurvivalBattleService.instance.isEnemy(troopUser, mapNode);
        boolean isNodeInBattle = mapNode.isInBattle();
        boolean isWarTroop = troopInfo.canJoinPVPBattle();
        LoggerService.debug("arriveNode user:{},node:{},troop:{},isEnemy:{},isNodeInBattle:{},isWarTroop:{}",troopInfo.getUserId(),mapNode.getId(),troopInfo.getId(),isEnemy,isNodeInBattle,isWarTroop);
        if (isWarTroop) {
            if (isNodeInBattle) {
                if (SurvivalBattleService.instance.needWaitBattle(troopInfo, mapNode)) {
                    SurvivalBattleService.instance.waitBattle(troopInfo);
                } else {
                    SurvivalBattleService.instance.joinBattle(troopInfo, mapNode);
                }
            } else {
                if (isEnemy) {
                    attackNode(troopInfo, mapNode);
                } else {
                    enterNode(troopInfo, mapNode);
                }
            }
        } else {
            enterNode(troopInfo, mapNode);
        }
    }

    public void finishMarch(long troopId) {
        SurvivalWarTroop troopInfo = getTroopInfo(troopId);
        SurvivalMarchingTroop troop = SurvivalMarchingTroopManager.getInstance(troopInfo.getWarId()).getTroopWrite(troopId);
        if (troop == null) {
            return;
        }

        if (troop.getTo() != troopInfo.getToNodeId()) {
            throw RPCExceptions.unknow();
        }
        SurvivalMapNode mapNode = SurvivalMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeWrite(troopInfo.getToNodeId());
        if (!mapNode.getMarchingTroops().containsKey(troopId)) { // 目标节点换了，部队撤回
            LoggerService.error("finish march node {} marching troops not contain troop {} tonode {}", mapNode.getId(), troopInfo.getId(), troopInfo.getToNodeId());
            withdraw(troopInfo);
            return;
        }
        SurvivalMapNodeManager.getInstance(mapNode.getWarId()).updateTroopCount(mapNode);
        LoggerService.debug("finish march at id{} warId {} userId {} node {}", new Object[] { troopInfo.getId(), troopInfo.getWarId(), troop.getUserId(), mapNode.getId() });
        arriveNode(troopInfo);
    }

//    public void spyNode(SurvivalWarTroop troopInfo, SurvivalMapNode toNode) {
//    	if (SurvivalBattleService.instance.isEnemy(troopInfo, toNode)) {
//            if (toNode.isInBattle()) {
//                SurvivalMailService.instance.sendSpyActiveMailFailed(troopInfo, toNode, SpyResult.Battle);
//            } else {
//                SurvivalMailService.instance.sendSpyActiveMailSuccess(troopInfo, toNode);
//                SurvivalMailService.instance.sendSpyPassiveMail(troopInfo, toNode);
//            }
//        }
//        withdraw(troopInfo);
//    }

    public void enterNode(SurvivalWarTroop troopInfo, SurvivalMapNode mapNode) {
    	if(SurvivalService.instance.isAllianceBaseNode(mapNode.getId())) {
    		LoggerService.debug("enterAllianceBaseNode safeRemove user:{},troop:{}",troopInfo.getUserId(),troopInfo.getId());
    		safeRemove(troopInfo);
    		return;
    	}
        SurvivalTroopService.instance.setTroopStatus(troopInfo, TroopStatus.stay);
        if(mapNode.isSurvivalMonster()) {
        	attackNode(troopInfo, mapNode);
        }else {
        	enterReinforceNode(troopInfo);
        }
    }

    private void attackNode(SurvivalWarTroop troopInfo, SurvivalMapNode mapNode) {
        SurvivalBattleService.instance.startBattle(mapNode);
        SurvivalBattleService.instance.joinBattle(troopInfo, mapNode);
    }

    public void enterReinforceNode(final SurvivalWarTroop troopInfo) {
        SurvivalMapNode mapNode = SurvivalMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeWrite(troopInfo.getToNodeId());
        SurvivalTroopService.instance.setTroopStatus(troopInfo, TroopStatus.stay);

//        if (troopInfo.getMarchType() == MarchType.spy) {
//            spyNode(troopInfo, mapNode);
//            return;
//        }
        if (SurvivalBattleService.instance.isEnemy(troopInfo, mapNode)) {
            withdraw(troopInfo);
            return;
        }

        troopInfo.setMarchType(MarchType.reinforce);

        update(troopInfo);
        SurvivalMarchingTroop marchingTroop = SurvivalMarchingTroopManager.getInstance(troopInfo.getWarId()).getTroopWrite(troopInfo.getId());
        if (marchingTroop != null) {
            marchingTroop.setMarchType(MarchType.reinforce);
            marchingTroop.update();
        }
        if (mapNode.getDefendTroops().containsKey(troopInfo.getId())) {
            return;
        }
        if (mapNode.getDefendTroops().containsValue(troopInfo.getUserId())) {
            if (mapNode.getUserId() == troopInfo.getUserId()) {
                withdraw(troopInfo);
                return;
            }
        }
        final SurvivalUserInfo troopUser = SurvivalService.instance.findSurvivalUser(troopInfo.getUserId());
        SurvivalWarReplayService.instance.logOccupyNode(troopInfo.getWarId(), mapNode.x(), mapNode.y(), mapNode.z(), mapNode.getId(), troopUser.getAllianceId());

        int reforcementLeftCount = getReforcementSoliderCountLeft(mapNode, troopInfo);
        if (reforcementLeftCount <= 0) {
            SurvivalScheduleEventManager.instance.submit(new SurvivalScheduleEvent() {
                @Override
                public void exec() {
                    WorldSurvivalMessageManager.instance.sendToUser(troopInfo.getUserId(), SurvivalViewService.instance.createReinforceSoldierLimitErrorResponse(troopUser));
                }
            });

            withdraw(troopInfo);
            LoggerService.debug("enterReinforceNode max limit withdraw user:{}",troopInfo.getUserId());
            return;
        } else if (reforcementLeftCount < troopInfo.getSoldierPop()) { // 分兵,
                                                                         // 撤回一部分士兵,
                                                                         // 分出一部分士兵
            int troopLimit = troopInfo.getTroopPowerLimit();
            double titanSoldierPencentLimit = getSendTitanSoldierPencentLimit(troopUser.getCityLevel());
            double fighterSoldierPercentLimit = GlobalConf.instance.getFighterBattleLimit() / ConstantConfig.base_percent_value;
            Map<Integer, Integer> allSoliders = Maps.newHashMap(troopInfo.getSoldiers());
            Map<Integer, Integer> reforcementSoliderMap;
            if (troopLimit > 0) {
                reforcementSoliderMap = WarriorConfManager.getInstance().getTopNSolider(allSoliders, reforcementLeftCount, troopLimit, titanSoldierPencentLimit, fighterSoldierPercentLimit);
            } else {
                reforcementSoliderMap = WarriorConfManager.getInstance().getTopNSolider(allSoliders, reforcementLeftCount);
            }
            Map<Integer, Integer> backSoliderMap = GameUtility.dec(allSoliders, reforcementSoliderMap);
            SurvivalWarTroop withdrawTroop = troopInfo.clone();
            withdrawTroop.clearResource();
            withdrawTroop.setSoldiers(backSoliderMap);
            withdrawTroop.setItemGids(new ArrayList<>());
            SurvivalTroopService.instance.create(withdrawTroop);
            SurvivalScheduleEventManager.instance.submit(new SurvivalScheduleEvent() {

                @Override
                public void exec() {
                    WorldSurvivalMessageManager.instance.sendToUser(troopInfo.getUserId(), SurvivalViewService.instance.createReinforceSoldierLimitErrorResponse(troopUser));
                }

            });
            withdraw(withdrawTroop);
            troopInfo.setSoldiers(reforcementSoliderMap);
            SurvivalTroopService.instance.update(troopInfo);
            List<SurvivalWarTitan> titans = SurvivalTitanService.instance.getTitans(troopInfo.getUserId());
            for (SurvivalWarTitan titan : titans) {
                if (backSoliderMap.getOrDefault(titan.getGid(), 0) > 0) {
                    titan.setTroopId(withdrawTroop.getId());
                    SurvivalTitanService.instance.updateTitan(titan);
                }
            }
            for (Entry<Integer, Integer> entry : backSoliderMap.entrySet()) {
                if (GlobalType.isFighter(entry.getKey()) && entry.getValue() > 0) {
                    SurvivalWarFighter fighter = SurvivalFighterService.instance.getFighter(troopInfo.getUserId(), withdrawTroop.getFighterId());
                    fighter.setTroopId(withdrawTroop.getId());
                    SurvivalFighterService.instance.updateFighter(fighter);
                }
            }
        }
        long oldNodeAlliId = mapNode.getAllianceId();
        mapNode.setAllianceId(troopUser.getAllianceId());
        long newNodeAlliId = mapNode.getAllianceId();
        if(oldNodeAlliId != newNodeAlliId) {
        	List<SurvivalWarBuff> buffs = SurvivalBuffService.instance.findBuffs(mapNode.getWarId(), mapNode.getId());
        	for(SurvivalWarBuff buff : buffs) {
        		SurvivalBuffService.instance.deleteBuff(buff, true);
        	}
        }
    	SurvivalNodeService.instance.updateSurvialNode(mapNode, null);
        mapNode.update();
//        if(troopInfo.getItemGids() != null && troopInfo.getItemGids().size() > 0) {
//    		List<Integer> afterJoinItemGids = Lists.newArrayList();
//    		for(Integer itemGid : troopInfo.getItemGids()) {
//    			if(itemGid > 0) {
//    				afterJoinItemGids.add(itemGid * -1);//乘以-1 代表这个道具是不需要返还的
//    			}
//    		}
//    		troopInfo.setItemGids(afterJoinItemGids);
//    		LoggerService.debug("enterReinforceNode user:{},itemGids:{}",troopInfo.getUserId(),troopInfo.getItemGids());
//        	SurvivalTroopService.instance.update(troopInfo);
//        }
        addDefencingTroopInNode(troopInfo);
    }

    public void createCityDefenceTroop(SurvivalMapNode node) {
//        if (!node.isCity()) {
//            throw RPCExceptions.unknow();
//        }
//        SurvivalUserInfo userInfo = SurvivalService.instance.findSurvivalUser(node.getUserId());
//
//        Map<Integer, Integer> soldiers = SurvivalArmyService.instance.getUserArmySoldiers(userInfo.getId());
//        SurvivalWarTroop troopInfo = SurvivalArmyService.instance.createTroop(userInfo, soldiers, true, 0, 0, 0, Lists.newArrayList(0, 0));
//        troopInfo.setFromNodeId(node.getId());
//        troopInfo.setToNodeId(node.getId());
//        troopInfo.setMarchType(MarchType.defence);
//        this.update(troopInfo);
//        SurvivalTroopService.instance.setTroopStatus(troopInfo, TroopStatus.battle);
//        SurvivalTroopService.instance.addDefencingTroopInNode(troopInfo);
    }

    public void processLogin(long userId) {
        List<SurvivalWarTroop> troopInfos = this.getTroopInfoList(userId);
        for (SurvivalWarTroop troopInfo : troopInfos) {
            try {
                SurvivalMapNode mapNode = SurvivalMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());

                switch (troopInfo.getStatus()) {
                case marching:
                    if (Time.nowLong() - troopInfo.getEndMarchTime() > 120000) {
                        LoggerService.error("found timeout troopinfo in marching, id {}, user {} node {}, withdraw it!", new Object[] { troopInfo.getId(), troopInfo.getUserId(), mapNode.getId() });
                        SurvivalTroopService.instance.withdraw(troopInfo);
                    }
                    break;
                case waitingAttack:
                    if (Time.nowLong() - troopInfo.getEndMarchTime() > 600000) {
                        if (!mapNode.isInBattle()) {
                            LoggerService.error("found troopinfo in waitingAttack without battle object, id {}, user {} node {}, withdraw it!", new Object[] { troopInfo.getId(), troopInfo.getUserId(),
                                    mapNode.getId() });
                            SurvivalTroopService.instance.withdraw(troopInfo);
                        } else {
                            SurvivalBattleService.instance.checkBattleIsFailed(mapNode);
                        }
                    }
                    break;
                case battle:
                    if (Time.nowLong() - troopInfo.getEndBattleTime() > 600000) {
                        if (!mapNode.isInBattle()) {
                            LoggerService.error("found troopinfo in battle without battle object, id {}, user {} node {}, safeRemove it!", new Object[] { troopInfo.getId(), troopInfo.getUserId(),
                                    mapNode.getId() });
                            SurvivalTroopService.instance.safeRemove(troopInfo);
                        } else {
                            SurvivalBattleService.instance.checkBattleIsFailed(mapNode);
                        }
                    }
                    break;
                case stay:
                    switch (troopInfo.getMarchType()) {
                    case defence:
                        if (!mapNode.isInBattle()) {
                            this.safeRemove(troopInfo);
                        } else {
                            SurvivalBattleService.instance.checkBattleIsFailed(mapNode);
                        }
                        break;
                    case reinforce:
                    	if (!mapNode.getDefendTroops().containsKey(troopInfo.getId())) {
                            SurvivalTroopService.instance.enterReinforceNode(troopInfo);
                        }
                        if (mapNode.isInBattle()) {
                            SurvivalBattleService.instance.checkBattleIsFailed(mapNode);
                        }
                        break;
                    case attack:
                        SurvivalTroopService.instance.withdraw(troopInfo);
                        break;
                    case spy:
                        break;
                    default:
                        break;
                    }
                    break;
                }
            } catch (Exception e) {
                LoggerService.error("login check of troop faield", e);
                SurvivalTroopService.instance.withdraw(troopInfo);
            }
        }
    }

    public void recallMarch(long userId, long troopId) {
        SurvivalWarTroop troopInfo = getTroopInfo(troopId);
        if (troopInfo == null)
            return;
        Assertion.notNull(troopInfo, RPCErrorType.ErrorDataError, "troopInfo  [%d , %d] doesn't exists", userId, troopId);
        Assertion.isFalse(isWithdraw(troopInfo), RPCErrorType.ErrorDataError, "troopInfo  [%d , %d] is withdrawing", userId, troopId);

        switch (troopInfo.getStatus()) {
        case marching:
        case rallying:
            withdraw(troopInfo);
            break;
        case stay:
            withdraw(troopInfo);
            break;
        case battle:
        case waitingAttack:
            throw RPCExceptions.error(RPCErrorType.ErrorRecallBattleTroop, "user %d recall troop %d in battle", userId, troopId);
        default:
            break;
        }
    }

    public void sendBackMarch(long userId, long troopId, MarchTimeType marchTimeType) {
        SurvivalWarTroop troopInfo = this.getTroopInfo(troopId);
        troopInfo.setMarchType(MarchType.sendback);
        update(troopInfo);
        SurvivalMapNode defCity = SurvivalMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeWrite(troopInfo.getToNodeId());
        if (defCity.isInBattle()) {
            return;
        }
        withdraw(troopInfo, marchTimeType);
    }

    public void sendBackRally(SurvivalWarTroop troopInfo) {
        SurvivalMapNode defCity = SurvivalMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeWrite(troopInfo.getToNodeId());
        if (defCity.isInBattle()) {
            return;
        }
        withdraw(troopInfo);
    }

    public int getUserTroopFightPower(SurvivalUserInfo user) {
        int result = 0;
        List<SurvivalWarTroop> list = getTroopInfoList(user.getId());
        for (SurvivalWarTroop t : list) {
            result += WarriorConfManager.getInstance().getWarriorPower(t.getSoldiers());
        }
        return result;
    }

    public void setTroopStatus(SurvivalWarTroop troopInfo, TroopStatus status) {
        troopInfo.setStatus(status);
        SurvivalTroopService.instance.update(troopInfo);
    }

    public List<SurvivalWarTroop> getReinforcingTroops(SurvivalMapNode node) {
        List<SurvivalWarTroop> ret = new ArrayList<SurvivalWarTroop>();
        for (Entry<Long, Long> entry : node.getDefendTroops().entrySet()) {
            if (entry.getValue() != node.getUserId()) {
                SurvivalWarTroop troopInfo = getTroopInfo(entry.getKey());
                if (troopInfo != null) {
                    ret.add(troopInfo);
                }
            }
        }
        return ret;
    }

    public void safeRemoveTroops(long userId) {
        List<SurvivalWarTroop> troops = SurvivalTroopService.instance.getTroopInfoList(userId);
        for (SurvivalWarTroop troop : troops) {
            SurvivalTroopService.instance.safeRemove(troop);
        }
    }


    public boolean isWithdraw(SurvivalWarTroop troopInfo) {
//        SurvivalMapNode mapNode = SurvivalMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
        WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserRead(troopInfo.getUserId());
        WorldSurvivalWar worldSurvivalWar = WorldSurvivalWarManager.getInstance().getWarRead(troopInfo.getWarId());
        long alliNodeBaseId = worldSurvivalWar.getAllianceBaseNodeId(user.getAllianceId()); 
        return troopInfo.getToNodeId() == alliNodeBaseId;
    }

//    public void recallTroopsWhenLeaveAlliance(long allianceId, long userId) {
//        List<SurvivalWarTroop> troops = SurvivalTroopService.instance.getTroopInfoList(userId);
//        for (SurvivalWarTroop troop : troops) {
//            if (troop.getStatus() == TroopStatus.stay) {
//                SurvivalMapNode tempNode = SurvivalMapNodeManager.getInstance(troop.getWarId()).getMapNodeRead(troop.getToNodeId());
//                if (SurvivalBattleService.instance.isEnemy(userId, tempNode))
//                    SurvivalTroopService.instance.withdraw(troop);
//            }
//        }
//    }

    /**
     * 退盟时,遣返所有已经驻防的友军
     */
//    public void deportacionTroopsWhenLeaveAlliance(SurvivalUserInfo userInfo) {
//        Set<SurvivalWarTroop> troops = Sets.newHashSet();
//        SurvivalWarNodeCity city = SurvivalCityNodeService.instance.getCity(userInfo.getId());
//        SurvivalMapNode node = SurvivalMapNodeManager.getInstance(city.getWarId()).getMapNodeRead(SurvivalCityNodeService.instance.getCityNode(userInfo.getId()));
//        for (SurvivalWarTroop troop : SurvivalTroopService.instance.getDefendTroopList(node.getId(), city.getWarId())) {
//            if (SurvivalBattleService.instance.isEnemy(troop.getUserId(), userInfo.getId())) {
//                troops.add(troop);
//            }
//        }
//        for (SurvivalWarTroop troopInfo : troops) {
//            SurvivalTroopService.instance.withdraw(troopInfo);
//        }
//    }

    public int getReforcementSoliderCountLeft(SurvivalMapNode mapNode, SurvivalWarTroop troopInfo) {
        int reforcementCapacity = getReforcementSoliderMaxCount(mapNode, troopInfo);
        int count = 0;
        for (SurvivalWarTroop troop : SurvivalTroopService.instance.getDefendTroopList(mapNode.getId(), mapNode.getWarId())) {
            count += troop.getSoldierPop();
        }
        LoggerService.debug("getReforcementSoliderCountLeft node:{},reforcementCapacity:{},count:{}",mapNode.getId(),reforcementCapacity,count);
        return reforcementCapacity - count;
    }

    public int getReforcementSoliderMaxCount(SurvivalMapNode mapNode, SurvivalWarTroop troopInfo) {
    	SurvivalWarNodeLevelConfig levelConfig = ConfigManager.getInstance().getSurvivalWarNodeLevelConfigMap().get(mapNode.getLevel());
    	if(levelConfig == null) {
    		LoggerService.debug("SurvivalWarNodeLevelConfig null nodeId:{}",mapNode.getId());
    		return 0;
    	}
        return levelConfig.getGarrison();
    }

    public void speedUpTroop(SurvivalWarTroop troopInfo, int timeLeft, int marchTime) {
        long oldEndMarchTime = troopInfo.getEndMarchTime();
        troopInfo.setMarchTime(marchTime);
        troopInfo.setStartPosition(troopInfo.getCurrentPosition());
        troopInfo.setStartMarchTime(Time.nowLong());
        troopInfo.setEndMarchTime(troopInfo.getStartMarchTime() + timeLeft);
        SurvivalTroopService.instance.update(troopInfo);

        SurvivalMarchingTroop marchingTroop = SurvivalMarchingTroopManager.getInstance(troopInfo.getWarId()).getTroopWrite(troopInfo.getId());
        marchingTroop.setEndMarchTime(troopInfo.getEndMarchTime());
        marchingTroop.setMarchTime(marchTime);
        marchingTroop.addSpeedUpCount();
        marchingTroop.update();
        updateBattleOnSpeedUpMarching(troopInfo, oldEndMarchTime);
        updateTroopViewOnSpeedUpMarching(troopInfo);
        SurvivalScheduleEventManager.instance.submit(new SurvivalFinishMarchEvent(troopInfo.getUserId(), troopInfo.getId(), troopInfo.getToNodeId(), troopInfo.getTimeLeft(), troopInfo.getWarId(), isTroopWithdraw(troopInfo)));
    }

    public void updateTroopViewOnSpeedUpMarching(SurvivalWarTroop troopInfo) {
        SurvivalMapNode mapNode = null;
        if (troopInfo.isRallyTroop() && !SurvivalTroopService.instance.isWithdraw(troopInfo)) {
            mapNode = SurvivalMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getRallyNodeId());
        } else {
            mapNode = SurvivalMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
        }
        Set<Long> userIds = new HashSet<Long>();
        if (SurvivalBattleService.instance.isEnemy(troopInfo, mapNode)) {
            WorldSurvivalAlliance defendAlliance = WorldSurvivalAllianceManager.getInstance().getMapNodeAlliance(mapNode);
            if (defendAlliance != null) {
                userIds.addAll(defendAlliance.getMembers());
            }
            WorldSurvivalAlliance troopAlliance = WorldSurvivalAllianceManager.getInstance().getTroopAlliance(troopInfo);
            if (troopAlliance != null) {
                userIds.addAll(troopAlliance.getMembers());
            }
        } else {
            WorldSurvivalAlliance defendAlliance = WorldSurvivalAllianceManager.getInstance().getMapNodeAlliance(mapNode);
            if (defendAlliance != null) {
                userIds.addAll(defendAlliance.getMembers());
            }
            for (WorldSurvivalAlliance attackAlliance : SurvivalAllianceBattleManager.getInstance(troopInfo.getWarId()).getAttackingAlliances(mapNode)) {
                userIds.addAll(attackAlliance.getMembers());
            }
        }
        userIds.add(troopInfo.getUserId());
        userIds.add(mapNode.getUserId());
        SurvivalOptimizeManager.sendUpdateSpeedUpAllianceBattleTroopMessage(userIds, troopInfo);
    }

    private void updateBattleOnSpeedUpMarching(SurvivalWarTroop troopInfo, long oldEndMarchTime) {
        SurvivalMapNode node = SurvivalMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
        if (node.isInBattle()) {
            SurvivalBattle battle = WorldSurvivalBattleManager.getInstance(node.getWarId()).getBattleRead(node.getBattleId());
            if (battle != null && !SurvivalBattleService.instance.needWaitBattle(troopInfo, node)) {
                boolean fullData = oldEndMarchTime > battle.getFinishTime();
                SurvivalBattleService.instance.addMarchingArmyToBattleWatcher(node, troopInfo.getId(), fullData);
            }
        }
    }

    public void checkTroopQueue(SurvivalUserInfo user) {
    	SurvivalWarConstantConf constantConf = ConfigManager.getInstance().getSurvivalWarConstantConf();
        int max = constantConf.getQueue();
        List<SurvivalWarTroop> troopInfoList = this.getTroopInfoList(user.getId());
        Assertion.isTrue(max > troopInfoList.size(), RPCErrorType.ErrorDataError, "User : %d , Max Troop Num : %d , Current Troop Num : %d", user.getId(), max, troopInfoList.size());
    }
    
    public void checkCanOccupy(SurvivalMapNode node,SurvivalUserInfo user) {
    	long allianceId = user.getAllianceId();
        Assertion.isTrue(WorldSurvivalMapManager.instance.canOccupy(node, allianceId), RPCErrorType.ErrorDataError, "User : %d , cant go there : %d", user.getId(), node.getId());
    }
    
    
    private double getSendTitanSoldierPencentLimit(int cityLevel) {
        List<Integer> titanBattleLimit = GlobalConf.instance.getTitanBattleLimit();
        double soldierPencentLimit = cityLevel <= ConfUtil.getDataLevel(titanBattleLimit.get(0)) ? titanBattleLimit.get(1) / ConstantConfig.base_percent_value :
                titanBattleLimit.get(2) / ConstantConfig.base_percent_value;
        return soldierPencentLimit;
    }
    
    public boolean isTroopWithdraw(SurvivalWarTroop troopInfo) {
    	SurvivalUserInfo userInfo = SurvivalService.instance.findSurvivalUser(troopInfo.getUserId());
    	WorldSurvivalWar war = WorldSurvivalWarManager.getInstance().getWarRead(troopInfo.getWarId());
    	long allianceBaseNodeId = war.getAllianceBaseNodeId(userInfo.getAllianceId());
    	
    	return troopInfo.getToNodeId() == allianceBaseNodeId;
    }
    
    public void returnTroopItem(SurvivalWarTroop troopInfo) {
    	RPCSWSyncReturnItem.Response response = new RPCSWSyncReturnItem.Response();
    	response.userItems = Lists.newArrayList();
    	for(Integer itemGid : troopInfo.getItemGids()) {
    		if(itemGid > 0) {
    			response.userItems.add(troopInfo.getUserId());
            	response.userItems.add((long)itemGid);
    		}
    	}
    	response.success = true;
    	WorldSurvivalMessageManager.instance.sendToUser(troopInfo.getUserId(), response);
    }

}
