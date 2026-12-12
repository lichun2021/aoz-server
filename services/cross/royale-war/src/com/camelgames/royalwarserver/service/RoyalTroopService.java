package com.camelgames.royalwarserver.service;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.SpyResult;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.Segment;
import com.camelgames.doomsdayserver.ServerEnums.MarchTimeType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWSyncReturnItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTroop;
import com.camelgames.doomsdayserver.royalwar.RoyalConfManager;
import com.camelgames.doomsdayserver.service.FighterService;
import com.camelgames.doomsdayserver.service.path.Int2;
import com.camelgames.royalwarserver.GameStorageManager;
import com.camelgames.royalwarserver.bean.RoyalUserInfo;
import com.camelgames.royalwarserver.bean.RoyalWarArmy;
import com.camelgames.royalwarserver.bean.RoyalWarFighter;
import com.camelgames.royalwarserver.bean.RoyalWarNodeCity;
import com.camelgames.royalwarserver.bean.RoyalWarTitan;
import com.camelgames.royalwarserver.bean.RoyalWarTroop;
import com.camelgames.royalwarserver.rpc.RoyalCommonResponse;
import com.camelgames.royalwarserver.schedule.RoyalFinishMarchEvent;
import com.camelgames.royalwarserver.schedule.RoyalScheduleEvent;
import com.camelgames.royalwarserver.schedule.RoyalScheduleEventManager;
import com.camelgames.royalwarserver.service.battle.RoyalBattleService;
import com.camelgames.royalwarserver.world.RoyalAllianceBattleManager;
import com.camelgames.royalwarserver.world.RoyalBattle;
import com.camelgames.royalwarserver.world.RoyalCityNode;
import com.camelgames.royalwarserver.world.RoyalMapNode;
import com.camelgames.royalwarserver.world.RoyalMapNodeManager;
import com.camelgames.royalwarserver.world.RoyalMapNodeTroopManager;
import com.camelgames.royalwarserver.world.RoyalMarchingTroop;
import com.camelgames.royalwarserver.world.RoyalMarchingTroopManager;
import com.camelgames.royalwarserver.world.RoyalTowerManager;
import com.camelgames.royalwarserver.world.WorldRoyalAlliance;
import com.camelgames.royalwarserver.world.WorldRoyalAllianceManager;
import com.camelgames.royalwarserver.world.WorldRoyalBattleManager;
import com.camelgames.royalwarserver.world.WorldRoyalMapManager;
import com.camelgames.royalwarserver.world.WorldRoyalMessageManager;
import com.camelgames.royalwarserver.world.WorldRoyalUser;
import com.camelgames.royalwarserver.world.WorldRoyalUserManager;
import com.camelgames.royalwarserver.world.WorldRoyalWar;
import com.camelgames.royalwarserver.world.WorldRoyalWarManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

public class RoyalTroopService {
    public static RoyalTroopService instance;

    public GameStorageManager storageManager;

    public RoyalTroopService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public RoyalWarTroop getTroopInfo(long troopId) {
        RoyalWarTroop troop = storageManager.get(RoyalWarTroop.class, troopId);
        if (troop == null) {
            LoggerService.debug("troop not found {}", troopId);
        }
        return troop;
    }

    public List<RoyalWarTroop> getMarchingTroopList(long nodeId, long warId, int battleField) {
        RoyalMapNode node = RoyalMapNodeManager.getInstance(warId, battleField).getMapNodeRead(nodeId);
        List<RoyalWarTroop> ret = new ArrayList<RoyalWarTroop>();
        for (Entry<Long, Long> entry : node.getMarchingTroops().entrySet()) {
            RoyalWarTroop troop = RoyalTroopService.instance.getTroopInfo(entry.getKey());
            if (troop != null) {
                ret.add(troop);
            } else {
                LoggerService.error("not found marching troop {] {} in {}", entry.getValue(), entry.getKey(), nodeId);
                RoyalMapNodeTroopManager.removeMarchingTroop(node.getId(), node.getWarId(), node.getBattleField(), entry.getKey());
            }
        }
        return ret;
    }


    
    public List<RoyalWarTroop> getTroopInfoListByWarId(long warId) {
        return this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from " + RoyalWarTroop.EntryName + " where war_id=" + warId, RoyalWarTroop.class, new Object[] {});
    }


    public List<RoyalWarTroop> getDefendTroopList(long nodeId, long warId,int battleField) {
        RoyalMapNode node = RoyalMapNodeManager.getInstance(warId,battleField).getMapNodeRead(nodeId);
        List<RoyalWarTroop> ret = new ArrayList<RoyalWarTroop>();
        for (Entry<Long, Long> entry : node.getDefendTroops().entrySet()) {
            RoyalWarTroop troop = RoyalTroopService.instance.getTroopInfo(entry.getKey());
            if (troop != null) {
                ret.add(troop);
            } else {
                LoggerService.error("not found defend troop {] {} in {}", entry.getValue(), entry.getKey(), nodeId);
                RoyalMapNodeTroopManager.removeDefendingTroop(node.getId(), node.getWarId(),node.getBattleField(), entry.getKey());
            }
        }
        return ret;
    }

    public List<RoyalWarTroop> getReinforceTroops(long uid) {
        List<RoyalWarTroop> list = getTroopInfoList(uid);
        List<RoyalWarTroop> result = new ArrayList<RoyalWarTroop>();
        for (RoyalWarTroop t : list) {
            if (t.getMarchType() == MarchType.reinforce) {
                result.add(t);
            }
        }

        return result;
    }

    public void delete(RoyalWarTroop troopInfo) {
        StackTraceElement[] traceElements = new RuntimeException().getStackTrace();
        LoggerService.debug("remove troopInfo {}, user {}, when {} {} {} {}", new Object[] { troopInfo.getId(), troopInfo.getUserId(), traceElements[0].toString(), traceElements[1].toString(),
                traceElements[2].toString(), traceElements[3].toString() });
        storageManager.delete(troopInfo);
        RoyalCommonResponse.addDeleteView(troopInfo.getUserId(), ViewTroop.class, troopInfo.getId());
    }

    public void update(RoyalWarTroop troopInfo) {
        storageManager.update(troopInfo);
        RoyalCommonResponse.addUpdateView(troopInfo.getUserId(), RoyalViewService.instance.createTroopView(troopInfo));
    }

    public void create(RoyalWarTroop troopInfo) {
        storageManager.create(troopInfo);
        RoyalCommonResponse.addCreateView(troopInfo.getUserId(), RoyalViewService.instance.createTroopView(troopInfo));
    }

    public int getMarchTime(RoyalWarTroop troopInfo, RoyalMapNode fromNode, RoyalMapNode targetNode, MarchType marchType, List<Integer> pathNodes,
                            boolean withdrawWithOldPath) {
        double distance = RoyalMapNode.distance(fromNode, targetNode);
        float pveMarchRate = 0f;
        if (troopInfo.getMarchType() == MarchType.attackRoyalMonster || targetNode.isRoyalMonster()) {
            pveMarchRate = troopInfo.getMarchPveRate();
        }
        int marchTime = 0;
        if (marchType == MarchType.spy) {
            return getSpyMarchTime(troopInfo.getUserId(), troopInfo.getMarchSpeed(), fromNode, targetNode, false);
        } else {
            Int2 from = new Int2(-1, -1);
            Int2 target = new Int2(-1, -1);
            List<Int2> path = new ArrayList<Int2>();
            double[] dis = new double[2];

            computePath(fromNode, targetNode, withdrawWithOldPath, pathNodes, from, target, path, dis, false);
            if (path.size() < 2) {
                LoggerService.error("can not find path!from=" + from.toString() + ", to=" + target.toString(),
                        new RuntimeException());
                return Integer.MAX_VALUE;
            }
            double totalDistance = dis[0];
            double blacklandDistance = dis[1];

            marchTime = (int) (computeMarchTime(troopInfo.getMarchSpeed(), totalDistance, blacklandDistance) / (1 + pveMarchRate));

            LoggerService.debug("userId {} troop {} marchTime {} distance {} blacklandDistance {} marchSpeed {} pveMarchRate {}", troopInfo.getUserId(), troopInfo.getId(), marchTime, totalDistance,
                    blacklandDistance, troopInfo.getMarchSpeed(), pveMarchRate);

            if (!withdrawWithOldPath) {
                pathNodes.clear();
                for (int i = 1; i < path.size() - 1; ++i) {
                    Int2 nodePos = path.get(i);
                    pathNodes.add((int) RoyalMapNode.toId(nodePos.x, nodePos.y));
                }
            }
        }

        return marchTime;
    }

    public void computePath(RoyalMapNode fromNode, RoyalMapNode targetNode, boolean withdrawWithOldPath, List<Integer> oldPathNodes, Int2 from, Int2 target,
                List<Int2> path, double[] distance, boolean viceBlackLand) {
        from.x = fromNode.x();
        from.y = fromNode.y();
        target.x = targetNode.x();
        target.y = targetNode.y();
        from.x += fromNode.getWidth() / 2;
        from.y += fromNode.getHeight() / 2;
        target.x += targetNode.getWidth() / 2;
        target.y += targetNode.getHeight() / 2;

        path.clear();
        if (!withdrawWithOldPath) {
            path.addAll(RoyalBigMapManager.instance.getJPSSubgoalCombinePath(from, target));
        } else {
            path.add(from);
            for (int nodeId : oldPathNodes) {
                int x = RoyalMapNode.idToX(nodeId);
                int y = RoyalMapNode.idToY(nodeId);
                path.add(new Int2(x, y));
            }
            path.add(target);
        }
        if (path.size() < 2) {
            return;
        }
        distance[0] = WorldRoyalMapManager.instance.computeDistance(path);
        distance[1] = WorldRoyalMapManager.instance.computeBlacklandDistance(path, viceBlackLand);
    }

    private int getSpyMarchTime(long userId, float marchSpeed, RoyalMapNode fromNode, RoyalMapNode targetNode, boolean viceBlackLand) {
        double fromX = fromNode.x() + 0.5f * fromNode.getWidth();
        double fromY = fromNode.y() + 0.5f * fromNode.getHeight();
        double targetX = targetNode.x() + 0.5f * targetNode.getWidth();
        double targetY = targetNode.y() + 0.5f * targetNode.getHeight();
        double distance = Segment.distance(fromX, fromY, targetX, targetY);
        double blacklandDistance = WorldRoyalMapManager.instance.computeBlacklandDistance(new Segment(fromX, fromY, targetX, targetY), viceBlackLand);
        int marchTime = (int) computeMarchTime(marchSpeed, distance, blacklandDistance);

        LoggerService.debug("user {} from {} to {} marchtype {} speed {} marchTime {} distance {} blacklandDistance {}", userId, fromX + "," + fromY,
                targetX + "," + targetY, MarchType.spy, marchSpeed, marchTime, distance, blacklandDistance);
        return marchTime;
    }

    public double computeMarchTime(float marchSpeed, double totalDistance, double blacklandDistance) {
        return (10
                + Math.ceil((totalDistance - blacklandDistance) / marchSpeed + blacklandDistance / (GlobalConf.instance.getBlacklandSpeedRate() * marchSpeed)))
                * Time.Second;
    }


    public void startTroop(RoyalWarTroop troopInfo) {
        RoyalMarchingTroop marchingTroop = RoyalMarchingTroopManager.getInstance(troopInfo.getWarId(),troopInfo.getBattleField()).getTroopWrite(troopInfo.getId());
        boolean create = marchingTroop == null;
        if (create) {
            marchingTroop = new RoyalMarchingTroop(troopInfo.getId(), troopInfo.getWarId(),troopInfo.getBattleField());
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
        marchingTroop.setPower(troopInfo.getPower());
        marchingTroop.setWithdrawing(RoyalTroopService.instance.isWithdraw(troopInfo));
        marchingTroop.genBlacklandIntersection();
        marchingTroop.setLastSpeedUpTime(0);
        marchingTroop.setSpeedUpCount(0);
        marchingTroop.setPathNodes(troopInfo.getPathNodes());
        marchingTroop.setItemGids(troopInfo.getItemGids());
        marchingTroop.setFighterAdvanceLevel(RoyalFighterService.instance.getFighterAdvanceLevel(troopInfo.getUserId(), troopInfo.getFighterId()));
        marchingTroop.setFighterSkinGid(RoyalFighterService.instance.getFighterSkinGid(troopInfo.getUserId(), troopInfo.getFighterId()));
        if (create) {
            marchingTroop.create();
        } else {
            marchingTroop.update();
        }
        addMarchingTroopInNode(marchingTroop);
        if (troopInfo.getTimeLeft() > 0) {
            RoyalScheduleEventManager.instance.submit(new RoyalFinishMarchEvent(troopInfo.getUserId(), troopInfo.getId(), troopInfo.getToNodeId(), troopInfo.getTimeLeft(), troopInfo.getWarId(), troopInfo.getBattleField()));
        } else {
            new RoyalFinishMarchEvent(troopInfo.getUserId(), troopInfo.getId(), troopInfo.getToNodeId(), troopInfo.getTimeLeft(), troopInfo.getWarId(), troopInfo.getBattleField()).exec();
        }
    }

    public RoyalWarTroop startMarch(RoyalUserInfo userInfo, Map<Integer, Integer> soldiers, Long fighterId, long targetNodeId, MarchType marchType, Map<Integer, Integer> resource, float marchSpeed,
            float marchPveRate, int power, int troopPowerLimit) {
        if (marchType == MarchType.spy) {
            soldiers = null;
        }
        RoyalWarNodeCity army = RoyalCityNodeService.instance.getCity(userInfo.getId());
        RoyalWarTroop troopInfo = RoyalArmyService.instance.createTroop(userInfo, soldiers, fighterId, marchSpeed, marchPveRate, power, troopPowerLimit);

        return startMarch(troopInfo, army.getNodeId(), targetNodeId, marchType, resource);
    }

    public RoyalWarTroop startMarch(RoyalWarTroop troopInfo, long fromNodeId, long targetNodeId, MarchType marchType, Map<Integer, Integer> resource) {
        return startMarch(troopInfo, fromNodeId, targetNodeId, marchType, resource, MarchTimeType.Calc);
    }

    public RoyalWarTroop startMarch(RoyalWarTroop troopInfo, long fromNodeId, long targetNodeId, MarchType marchType, Map<Integer, Integer> resource, MarchTimeType marchTimeType) {
        RoyalMapNode fromNode = RoyalMapNodeManager.getInstance(troopInfo.getWarId(),troopInfo.getBattleField()).getMapNodeWrite(fromNodeId); // 锁起始点
        RoyalMapNode targetNode = RoyalMapNodeManager.getInstance(troopInfo.getWarId(),troopInfo.getBattleField()).getMapNodeRead(targetNodeId);
        if (targetNode.isCity()) {
            RoyalUserInfo targetUser = RoyalService.instance.findRoyalUser(targetNode.getUserId());
            RoyalWarNodeCity targetArmy = RoyalCityNodeService.instance.getCity(targetNode.getUserId());
            Assertion.notNull(targetArmy, RPCErrorType.ErrorDataError, "RoyalTroopService startMarch targetArmy null");
            if (troopInfo.getUserId() != targetUser.getId() && targetNode.getId() != targetArmy.getNodeId()) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }
        }
        int marchTime = 0;
        List<Integer> pathNodes = new ArrayList<Integer>();
        if (marchTimeType == MarchTimeType.Calc) {
            marchTime = getMarchTime(troopInfo, fromNode, targetNode, marchType, pathNodes, false);
        } else if (marchTimeType == MarchTimeType.Second_3) {
            marchTime = 3000;
        } else if (marchTimeType == MarchTimeType.Now) {
            marchTime = 0;
        }
        troopInfo.setPathNodes(pathNodes);
        troopInfo.setFromNodeId(fromNode.getId());
        troopInfo.setToNodeId(targetNodeId);
        troopInfo.setMarchType(marchType);
        troopInfo.setStartMarchTime(Time.nowLong());
        marchTime = (int) Math.min(RoyalConfManager.instance.getMaxMarchTime() * 1000, marchTime);
        if (marchTimeType == MarchTimeType.Calc) {
            troopInfo.setEndMarchTime((troopInfo.getStartMarchTime() + (long) (marchTime * (1 - troopInfo.getStartPosition()))));
            LoggerService.debug("(long) (marchTime * (1 - troopInfo.getStartPosition()))" + (long) (marchTime * (1 - troopInfo.getStartPosition())));
        } else if (marchTimeType == MarchTimeType.Second_3) {
            troopInfo.setEndMarchTime(troopInfo.getStartMarchTime() + (long) marchTime);
        }

        troopInfo.setResources(resource);
        troopInfo.setMarchTime(marchTime);
        this.update(troopInfo);
        RoyalTroopService.instance.setTroopStatus(troopInfo, TroopStatus.marching);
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
    	maxSoliderNum = (int) Math.ceil(maxSoliderNum * (1 + RoyalBuffService.instance.getTroopSoldierLimitPercent(userId) / ConstantConfig.base_percent_value));
        LoggerService.debug("checkTroopSoldierCountLimit userId :{},buffAdd :{}",userId,RoyalBuffService.instance.getTroopSoldierLimitPercent(userId) / ConstantConfig.base_percent_value);
        Assertion.isTrue(total <= maxSoliderNum, RPCErrorType.ErrorTroopSoliderLimit, "user %d troop solider limit ,max %d, current %d", userId, maxSoliderNum, total);
    }


    public RoyalWarTroop startAttackMarch(RoyalUserInfo user, List<Integer> list, Long fighterId, long targetNodeId, float marchSpeed, float marchPveRate,List<Integer> itemGids) {
        RoyalWarNodeCity city = RoyalCityNodeService.instance.getCity(user.getId());
        Map<Integer, Integer> soldiers = GameUtility.convertIntListToMap(list);
        RoyalMapNode targetNode = RoyalMapNodeManager.getInstance(city.getWarId(),city.getBattleField()).getMapNodeRead(targetNodeId);
        if (targetNode.isCity()) {
        	if(itemGids == null || !itemGids.contains(GlobalType.itemRW2.id())) {
        		Assertion.isFalse(targetNode.hasProtect(), RPCErrorType.ErrorShieldOpen, "target user %d open peace shield", targetNode.getUserId());
        	}
        }
        else {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }

        // RoyaleOfflineMsgService.instance.pushOffline(targetNode.getUserId(),
        // NoticeType.AttackBegin, targetNode.getTypeId());
        long nodeId = RoyalCityNodeService.instance.getCityNode(user.getId());
        RoyalMapNodeManager.getInstance(city.getWarId(),city.getBattleField()).getMapNodeRead(nodeId).removeProtect();

//        return startMarch(user, soldiers, targetNode.getId(), MarchType.attack, null, marchSpeed, marchPveRate);
        return startItemAttackMarch(user, soldiers, fighterId, targetNode.getId(), MarchType.attack, null, marchSpeed, marchPveRate,itemGids);
    }
    
    
    public RoyalWarTroop startItemAttackMarch(RoyalUserInfo userInfo, Map<Integer, Integer> soldiers, Long fighterId, long targetNodeId, MarchType marchType, Map<Integer, Integer> resource, float marchSpeed,
            float marchPveRate, List<Integer> itemGids) {
    	
        RoyalWarNodeCity army = RoyalCityNodeService.instance.getCity(userInfo.getId());
        RoyalWarTroop troopInfo = RoyalArmyService.instance.createItemTroop(userInfo, soldiers, fighterId, false, marchSpeed, marchPveRate,itemGids);
    	
        RoyalMapNode fromNode = RoyalMapNodeManager.getInstance(troopInfo.getWarId(),troopInfo.getBattleField()).getMapNodeWrite(army.getNodeId()); // 锁起始点
        RoyalMapNode targetNode = RoyalMapNodeManager.getInstance(troopInfo.getWarId(),troopInfo.getBattleField()).getMapNodeRead(targetNodeId);
        if (targetNode.isCity()) {
            RoyalUserInfo targetUser = RoyalService.instance.findRoyalUser(targetNode.getUserId());
            RoyalWarNodeCity targetArmy = RoyalCityNodeService.instance.getCity(targetNode.getUserId());
            Assertion.notNull(targetArmy, RPCErrorType.ErrorDataError, "RoyalTroopService startMarch targetArmy null %d",targetNode.getUserId());
            if (troopInfo.getUserId() != targetUser.getId() && targetNode.getId() != targetArmy.getNodeId()) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }
        }
        int marchTime = 0;
        List<Integer> pathNodes = new ArrayList<Integer>();
        marchTime = getMarchTime(troopInfo, fromNode, targetNode, marchType, pathNodes, false);
        troopInfo.setPathNodes(pathNodes);
        troopInfo.setFromNodeId(fromNode.getId());
        troopInfo.setToNodeId(targetNodeId);
        troopInfo.setMarchType(marchType);
        troopInfo.setStartMarchTime(Time.nowLong());
        marchTime = (int) Math.min(RoyalConfManager.instance.getMaxMarchTime() * 1000, marchTime);
        troopInfo.setEndMarchTime((troopInfo.getStartMarchTime() + (long) (marchTime * (1 - troopInfo.getStartPosition()))));
        LoggerService.debug("(long) (marchTime * (1 - troopInfo.getStartPosition()))" + (long) (marchTime * (1 - troopInfo.getStartPosition())));

        troopInfo.setResources(resource);
        troopInfo.setMarchTime(marchTime);
        this.update(troopInfo);
        RoyalTroopService.instance.setTroopStatus(troopInfo, TroopStatus.marching);
        startTroop(troopInfo);
        return troopInfo;
    }
    

    public void startAttackRoyalMonsterMarch(RoyalUserInfo user, List<Integer> list, Long fighterId, long targetNodeId, float marchSpeed, float marchPveRate, int power, int troopPowerLimit) {
        RoyalWarNodeCity city = RoyalCityNodeService.instance.getCity(user.getId());
        Map<Integer, Integer> soliders = GameUtility.convertIntListToMap(list);
        RoyalMapNode targetNode = RoyalMapNodeManager.getInstance(city.getWarId(),city.getBattleField()).getMapNodeRead(targetNodeId);
        Assertion.isTrue(targetNode.isRoyalMonster(), RPCErrorType.ErrorDataError, "node:{} type:{}is not actNpcNode", targetNodeId, targetNode.getType());
        startMarch(user, soliders, fighterId, targetNodeId, MarchType.attackRoyalMonster, null, marchSpeed, marchPveRate, power, troopPowerLimit);
    }

//    public void startAttackRoyaleBarracks(RoyalUserInfo user, List<Integer> list, long targetNodeId, float marchSpeed, float marchPveRate, int totemGid) {
//        RoyalWarNodeCity city = RoyalCityNodeService.instance.getCity(user.getId());
//        Map<Integer, Integer> soliders = GameUtility.convertIntListToMap(list);
//        RoyalMapNode targetNode = RoyalMapNodeManager.getInstance(city.getWarId()).getMapNodeRead(targetNodeId);
//        Assertion.isTrue(targetNode.isRoyaleFixedNode(), RPCErrorType.ErrorDataError, "node:{} type:{}is not actNpcNode", targetNodeId, targetNode.getType());
//        Assertion.isFalse(targetNode.hasProtect(), RPCErrorType.ErrorShieldOpen, "node:{} type:{} is protected", targetNodeId, targetNode.getType());
//        startMarch(user, soliders, targetNodeId, MarchType.attackRoyaleBarracks, null, marchSpeed, marchPveRate, totemGid);
//    }

    public void startMonsterMarch(RoyalUserInfo user, List<Integer> list, long targetNodeId, float marchSpeed, float marchPveRate, int power, int troopPowerLimit) {
        Map<Integer, Integer> soldiers = GameUtility.convertIntListToMap(list);
        startMarch(user, soldiers, null, targetNodeId, MarchType.npc, null, marchSpeed, marchPveRate, power, troopPowerLimit);
    }

    public void startSpyMartch(RoyalUserInfo user, long targetNodeId, float marchSpeed, float marchPveRate, int power, int troopPowerLimit) {
        RoyalWarNodeCity city = RoyalCityNodeService.instance.getCity(user.getId());

        RoyalMapNode targetNode = RoyalMapNodeManager.getInstance(city.getWarId(),city.getBattleField()).getMapNodeRead(targetNodeId);
        
        if (targetNode.isCity()) {
    		Assertion.isFalse(targetNode.hasProtect(), RPCErrorType.ErrorShieldOpen, "target user %d open peace shield", targetNode.getUserId());
        }
        
        Assertion.isFalse(targetNode.isInBattle(), RPCErrorType.ErrorDataError, "target %d is in battle, cannot spy", targetNode.getId());
        RoyalMapNodeManager.getInstance(city.getWarId(),city.getBattleField()).getMapNodeRead(RoyalCityNodeService.instance.getCityNode(user.getId())).removeProtect();

        if (targetNode.isCity()) {
//            RoyaleOfflineMsgService.instance.pushOffline(targetNode.getUserId(), NoticeType.BeSpyed, 0);
        }

        RoyalMapNodeManager.getInstance(city.getWarId(),city.getBattleField()).getMapNodeRead(RoyalCityNodeService.instance.getCityNode(user.getId())).removeProtect();

        RoyalTroopService.instance.startMarch(user, null, null, targetNodeId, MarchType.spy, null, marchSpeed, marchPveRate, power, troopPowerLimit);
    }

    public void startReinforceMartch(RoyalUserInfo user, List<Integer> soldiersList, Long fighterId, long targetNodeId, float marchSpeed, float marchPveRate, int power, int troopPowerLimit) {
        RoyalWarNodeCity city = RoyalCityNodeService.instance.getCity(user.getId());
        Map<Integer, Integer> soldiers = GameUtility.convertIntListToMap(soldiersList);
        RoyalMapNode targetNode = RoyalMapNodeManager.getInstance(city.getWarId(),city.getBattleField()).getMapNodeRead(targetNodeId);
        if (targetNode.isCity()) {
            if (targetNode.getDefendTroops().values().contains(user.getId())) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }
        } else {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }

        if (RoyalBattleService.instance.isEnemy(targetNode.getUserId(), user.getId(), targetNode.getWarId())) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }

        RoyalTroopService.instance.startMarch(user, soldiers, fighterId, targetNodeId, MarchType.reinforce, null, marchSpeed, marchPveRate, power, troopPowerLimit);
    }

    public void safeRemove(RoyalWarTroop troopInfo) {

        RoyalArmyService.instance.returnTroopSoldiers(troopInfo);
        if(troopInfo.getItemGids() != null && troopInfo.getItemGids().size() > 0) {
        	returnTroopItem(troopInfo);
        	LoggerService.debug("safeRemove returnItem user:{},item:{}",troopInfo.getUserId(),troopInfo.getItemGids());
        }
        removeTroopInfo(troopInfo);
        RoyalTitanService.instance.titanBack(troopInfo.getUserId(), troopInfo.getId());
        RoyalFighterService.instance.FighterBackFromTroop(troopInfo.getUserId(), troopInfo.getId());
    }

    public void withdraw(RoyalWarTroop troopInfo, MarchTimeType marchTimeType) {
        if (isWithdraw(troopInfo)) {
            if (troopInfo.getEndMarchTime() < Time.nowLong()) {
                LoggerService.error("found withdraw arrived troop withdraw again, {} {}", troopInfo.getUserId(), troopInfo.getId());
                safeRemove(troopInfo);
            } else {
                LoggerService.error("found withdraw not arrived troop withdraw again, {} {}", troopInfo.getUserId(), troopInfo.getId());
            }
            return;
        }
        RoyalMapNodeManager.getInstance(troopInfo.getWarId(),troopInfo.getBattleField()).lockNode(troopInfo.getToNodeId()); // 锁起始点

        RoyalMapNode toNode = RoyalMapNodeManager.getInstance(troopInfo.getWarId(),troopInfo.getBattleField()).getMapNodeRead(troopInfo.getToNodeId());
        RoyalMapNode fromNode = RoyalMapNodeManager.getInstance(troopInfo.getWarId(),troopInfo.getBattleField()).getMapNodeRead(troopInfo.getFromNodeId());
        RoyalUserInfo user = RoyalService.instance.findRoyalUser(troopInfo.getUserId());
        if(troopInfo.getItemGids() != null && troopInfo.getItemGids().size() > 0) {
        	returnTroopItem(troopInfo);
        	LoggerService.debug("withdraw returnItem user:{},item:{}",troopInfo.getUserId(),troopInfo.getItemGids());
        	troopInfo.setItemGids(Lists.newArrayList());
        	RoyalTroopService.instance.update(troopInfo);
        }

        boolean isToCity = troopInfo.getToNodeId() == RoyalCityNodeService.instance.getCityNode(user.getId());
        boolean sameNode = troopInfo.getToNodeId() == troopInfo.getFromNodeId();
        if (isToCity || sameNode) {
            safeRemove(troopInfo);
        } else {
            fromNode = RoyalMapNodeManager.getInstance(troopInfo.getWarId(),troopInfo.getBattleField()).getMapNodeRead(RoyalCityNodeService.instance.getCityNode(user.getId()));

            float currentPosition = troopInfo.getCurrentPosition();
            LoggerService.debug("startTime {} endTime {} nowTime {} currentPosition{}", troopInfo.getStartMarchTime(), troopInfo.getEndMarchTime(), Time.nowLong(), troopInfo.getCurrentPosition());
            troopInfo.setStartPosition(1 - currentPosition);
            update(troopInfo);
            removeDefencingTroopInNode(troopInfo);
            removeMarchingTroop(troopInfo);
            removeWaitingAttackTroopInNode(troopInfo);

            startMarch(troopInfo, toNode.getId(), fromNode.getId(), troopInfo.getMarchType(), troopInfo.getResources(), marchTimeType);
        }
    }

    public void withdraw(RoyalWarTroop troopInfo) {
        withdraw(troopInfo, MarchTimeType.Calc);
    }

    public List<RoyalMapNode> getTroopMapNodes(RoyalWarTroop troopInfo) {
        long[] nodeIds = new long[] { troopInfo.getFromNodeId(), troopInfo.getToNodeId() };
        Arrays.sort(nodeIds);
        List<RoyalMapNode> nodes = new ArrayList<RoyalMapNode>();
        for (long nodeId : nodeIds) {
            nodes.add(RoyalMapNodeManager.getInstance(troopInfo.getWarId(),troopInfo.getBattleField()).getMapNodeRead(nodeId));
        }
        return nodes;
    }

    private void removeTroopInfo(RoyalWarTroop troopInfo) {
        removeMarchingTroop(troopInfo);
        removeWaitingAttackTroopInNode(troopInfo);
        removeDefencingTroopInNode(troopInfo);
        delete(troopInfo);
    }

    public void removeDefencingTroopInNode(RoyalWarTroop troopInfo) {
        List<RoyalMapNode> nodes = getTroopMapNodes(troopInfo);
        for (RoyalMapNode node : nodes) {
            if (node.getDefendTroops().containsKey(troopInfo.getId())) {
            	RoyalTowerManager.instance.beforeRemoveDefenceTroop(node, troopInfo);
                RoyalMapNodeTroopManager.removeDefendingTroop(node.getId(), troopInfo.getWarId(), node.getBattleField(),troopInfo.getId());
                RoyalTowerManager.instance.afterRemoveDefenceTroop(node, troopInfo);
                if (node.getUserId() == UserInfo.NO_USER) {
                    RoyalAllianceBattleManager.getInstance(troopInfo.getWarId()).removeAllianceBattleWithDefendingTroop(troopInfo, node);
                }
                RoyalAllianceBattleManager.getInstance(troopInfo.getWarId()).delete(troopInfo);
                if (node.isCity()) {
                    RoyalCommonResponse.getUpdate(node.getUserId()).reinforced = RoyalMapNodeManager.getInstance(troopInfo.getWarId(),troopInfo.getBattleField()).isReinfored(RoyalMapNodeManager.getInstance(troopInfo
                            .getWarId(),troopInfo.getBattleField()).getMapNodeRead(node.getId())) ? 1 : 0;
                } else {
                    resortDefendsTroops(node);
                }
                if (node.getId() == troopInfo.getFromNodeId()) {
                    LoggerService.debug("troop id {} user {} found in from node {} defending troops", troopInfo.getId(), troopInfo.getUserId(), node.getId());
                }
            }
        }
    }

    public void resortDefendsTroops(RoyalMapNode node) {
        if (!node.getDefendTroops().isEmpty()) {
            long maxRallyCountTroop = 0;
            int maxCount = 0;
            Map<Long, Long> troops = node.getDefendTroops();
            RoyalMapNodeTroopManager.setFirstDefendTroop(node.getId(), node.getWarId(), node.getBattleField(),maxRallyCountTroop);
        }
    }

    public void addDefencingTroopInNode(RoyalWarTroop troopInfo) {
        removeMarchingTroop(troopInfo);
        removeWaitingAttackTroopInNode(troopInfo);
        RoyalMapNode node = RoyalMapNodeManager.getInstance(troopInfo.getWarId(),troopInfo.getBattleField()).getMapNodeRead(troopInfo.getToNodeId());
        RoyalTowerManager.instance.beforeAddDefenceTroop(node, troopInfo);
        RoyalMapNodeTroopManager.addDefendingTroop(node.getId(), node.getWarId(), node.getBattleField(),troopInfo.getId(), troopInfo.getUserId());
        RoyalTowerManager.instance.afterAddDefenceTroop(node, troopInfo);
        RoyalAllianceBattleManager.getInstance(troopInfo.getWarId()).add(troopInfo);
        if (node.isCity()) {
            RoyalCommonResponse.getUpdate(node.getUserId()).reinforced = RoyalMapNodeManager.getInstance(troopInfo.getWarId(),troopInfo.getBattleField()).isReinfored(RoyalMapNodeManager.getInstance(troopInfo.getWarId(),troopInfo.getBattleField())
                    .getMapNodeRead(node.getId())) ? 1 : 0;
        }

    }

    public void removeWaitingAttackTroopInNode(RoyalWarTroop troopInfo) {
        List<RoyalMapNode> nodes = getTroopMapNodes(troopInfo);
        for (RoyalMapNode node : nodes) {
            if (node.getWaitingAttackTroops().containsKey(troopInfo.getId())) {
                RoyalMapNodeTroopManager.removeWaitingAttackTroop(node.getId(), node.getWarId(), node.getBattleField(),troopInfo.getId(), null);
                RoyalAllianceBattleManager.getInstance(troopInfo.getWarId()).delete(troopInfo);
                if (node.getId() == troopInfo.getFromNodeId()) {
                    LoggerService.debug("troop id {} user {} found in from node {} attacking troops", troopInfo.getId(), troopInfo.getUserId(), node.getId());
                }
            }
        }
    }

    public void addWaitingAttackTroopInNode(RoyalWarTroop troopInfo, long battleId, String invokeName) {
        RoyalMapNodeTroopManager.addWaitingAttackTroop(troopInfo.getToNodeId(), troopInfo.getWarId(), troopInfo.getBattleField(),troopInfo.getId(), troopInfo.getUserId(), battleId, invokeName);
        RoyalAllianceBattleManager.getInstance(troopInfo.getWarId()).add(troopInfo);
    }


    public void addMarchingTroopInNode(RoyalMarchingTroop troop) {
        RoyalMapNode toNode = RoyalMapNodeManager.getInstance(troop.getWarId(),troop.getBattleField()).getMapNodeRead(troop.getTo());
        RoyalWarTroop troopInfo = this.getTroopInfo(troop.getId());
        if (toNode.isInBattle()) {
            // to node 没锁有可能有脏数据
            RoyalBattle battle = WorldRoyalBattleManager.getInstance(toNode.getWarId(),toNode.getBattleField()).getBattleRead(toNode.getBattleId(),toNode.getBattleField());
            if (battle != null && !RoyalBattleService.instance.needWaitBattle(troopInfo, toNode)) {
                RoyalBattleService.instance.addMarchingArmyToBattleWatcher(toNode, troop.getId(), true);
            }
        }
        RoyalTowerManager.instance.addMarchingTroop(toNode, troopInfo);
        RoyalMapNodeTroopManager.addMarchingTroop(troop.getTo(), troopInfo.getWarId(), troopInfo.getBattleField(),troop.getId(), troop.getUserId());
        RoyalAllianceBattleManager.getInstance(troopInfo.getWarId()).add(troopInfo);
    }

    public void removeMarchingTroop(RoyalWarTroop troopInfo) {
        RoyalMarchingTroop troop = RoyalMarchingTroopManager.getInstance(troopInfo.getWarId(),troopInfo.getBattleField()).getTroopWrite(troopInfo.getId());
        if (troop != null) {
            troop.delete();
            List<RoyalMapNode> nodes = getTroopMapNodes(troopInfo);
            for (RoyalMapNode node : nodes) {
                if (node.getMarchingTroops().containsKey(troopInfo.getId())) {
                	RoyalTowerManager.instance.removeMarchingTroop(node, troopInfo);
                    RoyalMapNodeTroopManager.removeMarchingTroop(node.getId(), troopInfo.getWarId(),troopInfo.getBattleField(), troopInfo.getId());
                    if (node.isInBattle()) {
                        if (troopInfo.getStatus() == TroopStatus.marching) {
                            RoyalBattleService.instance.removeMarchingArmyToBattle(node, troop);
                        }
                    }

                    RoyalAllianceBattleManager.getInstance(troopInfo.getWarId()).delete(troopInfo);

                    if (node.getId() == troopInfo.getFromNodeId()) {
                        LoggerService.debug("troop id {} user {} found in from node {} marching troops", troopInfo.getId(), troopInfo.getUserId(), node.getId());
                    }
                }
            }
        }
    }

    public void arriveNode(RoyalWarTroop troopInfo) {
        RoyalUserInfo troopUser = RoyalService.instance.findRoyalUser(troopInfo.getUserId());
        RoyalMapNode mapNode = RoyalMapNodeManager.getInstance(troopInfo.getWarId(),troopInfo.getBattleField()).getMapNodeWrite(troopInfo.getToNodeId());
        RoyalTroopService.instance.setTroopStatus(troopInfo, TroopStatus.stay);
        boolean isEnemy = RoyalBattleService.instance.isEnemy(troopUser, mapNode);
        boolean isNodeInBattle = mapNode.isInBattle();
        boolean isWarTroop = troopInfo.canJoinPVPBattle();
        if (isWarTroop) {
            if (isNodeInBattle) {
                if (RoyalBattleService.instance.needWaitBattle(troopInfo, mapNode)) {
                    RoyalBattleService.instance.waitBattle(troopInfo, mapNode.getBattleId(), "arriveNode");
                } else {
                    RoyalBattleService.instance.joinBattle(troopInfo, mapNode);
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
        RoyalWarTroop troopInfo = getTroopInfo(troopId);
        if (troopInfo == null) {
            return;
        }
        RoyalMarchingTroop troop = RoyalMarchingTroopManager.getInstance(troopInfo.getWarId(),troopInfo.getBattleField()).getTroopWrite(troopId);
        if (troop == null) {
            return;
        }

        if (troop.getTo() != troopInfo.getToNodeId()) {
            throw RPCExceptions.unknow();
        }
        RoyalMapNode mapNode = RoyalMapNodeManager.getInstance(troopInfo.getWarId(),troopInfo.getBattleField()).getMapNodeWrite(troopInfo.getToNodeId());
        if (!mapNode.getMarchingTroops().containsKey(troopId)) { // 目标节点换了，部队撤回
            LoggerService.debug("finish march node {} marching troops not contain troop {} tonode {}", mapNode.getId(), troopInfo.getId(), troopInfo.getToNodeId());
            withdraw(troopInfo);
            return;
        }

        LoggerService.debug("finish march at id{} node {}, type {}", new Object[] { troopInfo.getId(), mapNode.getId(), mapNode.getType() });
        arriveNode(troopInfo);
    }

    /**
     * 侦查的三种情况: 1.侦查敌人 2.侦查敌方联盟建筑 3.侦查被非同盟玩家占领的采集点（采集点只能被玩家占领，不能被同盟占领）,不包括超级采集点
     */
    public void spyNode(RoyalWarTroop troopInfo, RoyalMapNode toNode) {
        if (toNode.isEmpty()) {
            RoyalMailService.instance.sendSpyActiveMailFailed(troopInfo, toNode, SpyResult.NodeEmpty);
        } else {
            if (RoyalBattleService.instance.isEnemy(troopInfo, toNode)) {
                if (toNode.isInBattle()) {
                    RoyalMailService.instance.sendSpyActiveMailFailed(troopInfo, toNode, SpyResult.Battle);
                } else if (toNode.hasFog()) {
                    RoyalMailService.instance.sendSpyActiveMailFailed(troopInfo, toNode, SpyResult.Fog);
                } else if (toNode.hasProtect()) {
                    RoyalMailService.instance.sendSpyActiveMailFailed(troopInfo, toNode, SpyResult.Protect);
                } else {
                    RoyalMailService.instance.sendSpyActiveMailSuccess(troopInfo, toNode);
                    RoyalMailService.instance.sendSpyPassiveMail(troopInfo, toNode);
                }
            }
        }
        withdraw(troopInfo);
    }

    public void enterNode(RoyalWarTroop troopInfo, RoyalMapNode mapNode) {
        RoyalTroopService.instance.setTroopStatus(troopInfo, TroopStatus.stay);
        if (mapNode.isBlock() || mapNode.isEmpty()) {
            withdraw(troopInfo);
            return;
        }
        switch (mapNode.getType()) {
//        case mapRoyalWarBarracks1:
//        case mapRoyalWarBarracks2:
//        case mapRoyalWarBarracks3:
//            if (troopInfo.isRallyLeader()) {
//                RoyaleRallyService.instance.rallyReinforce(troopInfo);
//            } else {
//                enterReinforceNode(troopInfo);
//            }
//            break;
        case mapCity:
            arriveCity(troopInfo, (RoyalCityNode) mapNode);
            break;
        default:
            throw RPCExceptions.unknow();
        }
    }

	private void attackNode(RoyalWarTroop troopInfo, RoyalMapNode mapNode) {
        if (mapNode.hasProtect() && (troopInfo.getItemGids() == null || !troopInfo.getItemGids().contains(GlobalType.itemRW2.id()))) {//没带穿透护罩道具的返回
            this.withdraw(troopInfo);
        } else {
            if (!RoyalBattleService.instance.isEnemy(troopInfo, mapNode)) {
                this.withdraw(troopInfo);
            } else {
                RoyalBattleService.instance.startBattle(mapNode);
                RoyalBattleService.instance.joinBattle(troopInfo, mapNode);
            }
        }
    }

    private void arriveCity(RoyalWarTroop troopInfo, RoyalCityNode cityNode) {
        if (cityNode.getUserId() == troopInfo.getUserId()) {
            update(troopInfo);
            boolean stageChange = false;
            WorldRoyalWar war = WorldRoyalWarManager.getInstance().getWarRead(troopInfo.getWarId());
            if(war != null) {
            	List<Integer> stageChangeTimes = Lists.newArrayList(war.getFight1S2(), war.getFight1S3(), war.getFight2S2(), war.getFight2S3(), war.getFight3S2(), war.getFight3S3());
                int now = Time.nowInt();
                for (int stageChangeTime : stageChangeTimes) {
                    if(Math.abs(now - stageChangeTime) < 2) {
                    	stageChange = true;
                    	break;
                    }
                }
            }
            
            if(!stageChange) {
            	safeRemove(troopInfo);
            }

            if (troopInfo.getMarchType() == MarchType.spy) {
//                RoyaleOfflineMsgService.instance.pushOffline(troopInfo.getUserId(), NoticeType.SpyTroopReturnCity, 0);
            } else if (troopInfo.getMarchType() == MarchType.attack) {
//                RoyaleOfflineMsgService.instance.pushOffline(troopInfo.getUserId(), NoticeType.AttackReturn, 0);
            }
        } else {
            switch (troopInfo.getMarchType()) {
            case reinforce:
                enterReinforceNode(troopInfo);
                break;
            case spy:
                spyNode(troopInfo, cityNode);
                break;
//            case joinRally:
//                RoyaleRallyService.instance.joinRally(troopInfo);
//                break;
            default:
                withdraw(troopInfo);
                break;
            }
        }
    }

    public void enterReinforceNode(final RoyalWarTroop troopInfo) {
        RoyalMapNode mapNode = RoyalMapNodeManager.getInstance(troopInfo.getWarId(), troopInfo.getBattleField()).getMapNodeWrite(troopInfo.getToNodeId());
        RoyalTroopService.instance.setTroopStatus(troopInfo, TroopStatus.stay);

        if (troopInfo.getMarchType() == MarchType.spy) {
            spyNode(troopInfo, mapNode);
            return;
        }


        if (RoyalBattleService.instance.isEnemy(troopInfo, mapNode)) {
            withdraw(troopInfo);
            return;
        }

        troopInfo.setMarchType(MarchType.reinforce);

        update(troopInfo);
        if (mapNode.getDefendTroops().containsKey(troopInfo.getId())) {
            return;
        }
        if (mapNode.getDefendTroops().containsValue(troopInfo.getUserId())) {
            if (!(mapNode.isCity() && mapNode.getUserId() == troopInfo.getUserId())) {
                withdraw(troopInfo);
                return;
            }
        }
        final RoyalUserInfo troopUser = RoyalService.instance.findRoyalUser(troopInfo.getUserId());
        // 判断目标玩家是否满足被协防的条件
        if (mapNode.getType() == GlobalType.mapCity) {
            RoyalCommonResponse.getUpdate(mapNode.getUserId()).reinforced = 1;
        }

        int reforcementLeftCount = getReforcementSoliderCountLeft(mapNode, troopInfo);
        if (reforcementLeftCount <= 0) {
            RoyalScheduleEventManager.instance.submit(new RoyalScheduleEvent() {
                @Override
                public void exec() {
                    WorldRoyalMessageManager.instance.sendToUser(troopInfo.getUserId(), RoyalViewService.instance.createReinforceSoldierLimitErrorResponse(troopUser));
                }
            });

            withdraw(troopInfo);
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
            RoyalWarTroop withdrawTroop = troopInfo.clone();
            withdrawTroop.clearResource();
            withdrawTroop.setSoldiers(backSoliderMap);
//            withdrawTroop.setTotemGid(0);
            RoyalTroopService.instance.create(withdrawTroop);
            RoyalScheduleEventManager.instance.submit(new RoyalScheduleEvent() {

                @Override
                public void exec() {
                    WorldRoyalMessageManager.instance.sendToUser(troopInfo.getUserId(), RoyalViewService.instance.createReinforceSoldierLimitErrorResponse(troopUser));
                }

            });
            withdraw(withdrawTroop);
            troopInfo.setSoldiers(reforcementSoliderMap);
            RoyalTroopService.instance.update(troopInfo);
            List<RoyalWarTitan> titans = RoyalTitanService.instance.getTitans(troopInfo.getUserId());
            for (RoyalWarTitan titan : titans) {
                if (backSoliderMap.getOrDefault(titan.getGid(), 0) > 0) {
                    titan.setTroopId(withdrawTroop.getId());
                    RoyalTitanService.instance.updateTitan(titan);
                }
            }
            for (Entry<Integer, Integer> entry : backSoliderMap.entrySet()) {
                if (GlobalType.isFighter(entry.getKey()) && entry.getValue() > 0) {
                    RoyalWarFighter fighter = RoyalFighterService.instance.getFighter(troopInfo.getUserId(), withdrawTroop.getFighterId());
                    fighter.setTroopId(withdrawTroop.getId());
                    RoyalFighterService.instance.updateFighter(fighter);
                }
            }
        }
        addDefencingTroopInNode(troopInfo);
    

    }

    private double getSendTitanSoldierPencentLimit(int cityLevel) {
        List<Integer> titanBattleLimit = GlobalConf.instance.getTitanBattleLimit();
        double soldierPencentLimit = cityLevel <= ConfUtil.getDataLevel(titanBattleLimit.get(0)) ? titanBattleLimit.get(1) / ConstantConfig.base_percent_value :
                titanBattleLimit.get(2) / ConstantConfig.base_percent_value;
        return soldierPencentLimit;
    }

    public List<RoyalWarTroop> getTroopInfoList(long userId) {
        List<RoyalWarTroop> ret = Lists.newArrayList();
        if (userId != UserInfo.NPC_USER) {
            WorldRoyalUser user = WorldRoyalUserManager.getInstance().getUserRead(userId);
            List<RoyalWarTroop> troops = storageManager.query(RoyalWarTroop.class, userId);
            for (RoyalWarTroop troop : troops) {
                if (troop.getWarId() == user.getJoinWarId()) {
                    ret.add(troop);
                }
            }
        }
        return ret;
    }

    public boolean isWithdraw(RoyalWarTroop troopInfo) {
        return RoyalTroopService.instance.isToSelfCity(troopInfo);
    }

    public boolean isToSelfCity(RoyalWarTroop troopInfo) {
        RoyalMapNode mapNode = RoyalMapNodeManager.getInstance(troopInfo.getWarId(), troopInfo.getBattleField()).getMapNodeRead(troopInfo.getToNodeId());
        return (mapNode.getUserId() == troopInfo.getUserId() && mapNode.isCity());
    }

    public void safeRemoveTroops(long userId) {
        List<RoyalWarTroop> troops = RoyalTroopService.instance.getTroopInfoList(userId);
        for (RoyalWarTroop troop : troops) {
            RoyalTroopService.instance.safeRemove(troop);
        }
    }

    public void createCityDefenceTroop(RoyalMapNode node) {
        if (!node.isCity()) {
            throw RPCExceptions.unknow();
        }

        RoyalUserInfo userInfo = RoyalService.instance.findRoyalUser(node.getUserId());

        Map<Integer, Integer> soldiers = Maps.newHashMap(RoyalArmyService.instance.getUserArmySoldiers(userInfo.getId()));
        int soldiersCount = WarriorConfManager.getInstance().getSoldierCount(soldiers);
        if (soldiersCount >= GlobalConf.instance.getTitanDefendSoldierLimit()) {
            List<RoyalWarTitan> titans = RoyalTitanService.instance.getTitans(userInfo.getId());
            for(RoyalWarTitan titan : titans) {
                if(titan.isTitanIdle()) {
                    soldiers.put(titan.getGid(), 1);
                }
            }
        }
        Long fighterId = null;
        if (soldiersCount >= GlobalConf.instance.getFighterDefendSoldierLimit()) {
            RoyalWarFighter fighter = RoyalFighterService.instance.findHighestPowerFighter(userInfo.getId());
            if (fighter != null) {
                soldiers.put(fighter.getGid(), 1);
                fighterId = fighter.getGameFighterId();
            }
        }
        RoyalWarArmy army = RoyalArmyService.instance.getUserArmy(userInfo.getId());
        Map<Integer, Integer> puppets = army.getPuppetMap();
        army.clearPuppet();
        RoyalArmyService.instance.update(army);
        soldiers.putAll(puppets);
        RoyalWarTroop troopInfo = RoyalArmyService.instance.createTroop(userInfo, soldiers, fighterId,0, 0, 0, 0);
        troopInfo.setFromNodeId(node.getId());
        troopInfo.setToNodeId(node.getId());
        troopInfo.setMarchType(MarchType.defence);
        this.update(troopInfo);
        RoyalTroopService.instance.setTroopStatus(troopInfo, TroopStatus.battle);
        RoyalTroopService.instance.addDefencingTroopInNode(troopInfo);
    }

    public void processLogin(long userId) {
        List<RoyalWarTroop> troopInfos = this.getTroopInfoList(userId);
        for (RoyalWarTroop troopInfo : troopInfos) {
            try {
                RoyalMapNode mapNode = RoyalMapNodeManager.getInstance(troopInfo.getWarId(),troopInfo.getBattleField()).getMapNodeRead(troopInfo.getToNodeId());

                switch (troopInfo.getStatus()) {
                case rallying:
                    break;
                case marching:
                    if (Time.nowLong() - troopInfo.getEndMarchTime() > 120000) {
                        LoggerService.error("found timeout troopinfo in marching, id {}, user {} node {}, withdraw it!", new Object[] { troopInfo.getId(), troopInfo.getUserId(), mapNode.getId() });
                        RoyalTroopService.instance.withdraw(troopInfo);
                    }
                    break;
                case waitingAttack:
                    if (Time.nowLong() - troopInfo.getEndMarchTime() > 600000) {
                        if (!mapNode.isInBattle()) {
                            LoggerService.error("found troopinfo in waitingAttack without battle object, id {}, user {} node {}, withdraw it!", new Object[] { troopInfo.getId(), troopInfo.getUserId(),
                                    mapNode.getId() });
                            RoyalTroopService.instance.withdraw(troopInfo);
                        } else {
                            RoyalBattleService.instance.checkBattleIsFailed(mapNode);
                        }
                    }
                    break;
                case battle:
                    if (Time.nowLong() - troopInfo.getEndBattleTime() > 600000) {
                        if (!mapNode.isInBattle()) {
                            LoggerService.error("found troopinfo in battle without battle object, id {}, user {} node {}, safeRemove it!", new Object[] { troopInfo.getId(), troopInfo.getUserId(),
                                    mapNode.getId() });
                            RoyalTroopService.instance.safeRemove(troopInfo);
                        } else {
                            RoyalBattleService.instance.checkBattleIsFailed(mapNode);
                        }
                    }
                    break;
                case stay:
                    switch (troopInfo.getMarchType()) {
                    case defence:
                        if (!mapNode.isInBattle()) {
                            this.safeRemove(troopInfo);
                        } else {
                            RoyalBattleService.instance.checkBattleIsFailed(mapNode);
                        }
                        break;
                    case reinforce:
                        if (mapNode.getId() == RoyalCityNodeService.instance.getCityNode(userId)) {
                            this.safeRemove(troopInfo);
                        } else if (!mapNode.getDefendTroops().containsKey(troopInfo.getId())) {
                            RoyalTroopService.instance.enterReinforceNode(troopInfo);
                        }
                        if (mapNode.isInBattle()) {
                            RoyalBattleService.instance.checkBattleIsFailed(mapNode);
                        }
                        break;
                    case attack:
                        RoyalTroopService.instance.withdraw(troopInfo);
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
                RoyalTroopService.instance.withdraw(troopInfo);
            }
        }
    }

    public void recallMarch(long userId, long troopId) {
        RoyalWarTroop troopInfo = getTroopInfo(troopId);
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
        RoyalWarTroop troopInfo = this.getTroopInfo(troopId);
        if (troopInfo == null) {
            return;
        }
        troopInfo.setMarchType(MarchType.sendback);
        update(troopInfo);
        RoyalMapNode defCity = RoyalMapNodeManager.getInstance(troopInfo.getWarId(),troopInfo.getBattleField()).getMapNodeWrite(troopInfo.getToNodeId());
        if (defCity.isInBattle()) {
            return;
        }
        withdraw(troopInfo, marchTimeType);
    }

    public void sendBackRally(RoyalWarTroop troopInfo) {
        RoyalMapNode defCity = RoyalMapNodeManager.getInstance(troopInfo.getWarId(),troopInfo.getBattleField()).getMapNodeWrite(troopInfo.getToNodeId());
        if (defCity.isInBattle()) {
            return;
        }
        withdraw(troopInfo);
    }

    public int getUserTroopFightPower(RoyalUserInfo user) {
        int result = 0;
        List<RoyalWarTroop> list = getTroopInfoList(user.getId());
        for (RoyalWarTroop t : list) {
            result += WarriorConfManager.getInstance().getWarriorPower(t.getSoldiers());
        }
        return result;
    }

    public void setTroopStatus(RoyalWarTroop troopInfo, TroopStatus status) {
        troopInfo.setStatus(status);
        RoyalTroopService.instance.update(troopInfo);
    }

    public List<RoyalWarTroop> getReinforcingTroops(RoyalMapNode node) {
        List<RoyalWarTroop> ret = new ArrayList<RoyalWarTroop>();
        for (Entry<Long, Long> entry : node.getDefendTroops().entrySet()) {
            if (entry.getValue() != node.getUserId()) {
                RoyalWarTroop troopInfo = getTroopInfo(entry.getKey());
                if (troopInfo != null) {
                    ret.add(troopInfo);
                }
            }
        }
        return ret;
    }


    /**
     * 退盟时,召回所有已经驻防在联盟建筑, 联盟其他玩家, 或者正在采集超级采集点的部队
     */
    public void recallTroopsWhenLeaveAlliance(long allianceId, long userId) {
        List<RoyalWarTroop> troops = RoyalTroopService.instance.getTroopInfoList(userId);
        for (RoyalWarTroop troop : troops) {
            if (troop.getStatus() == TroopStatus.stay) {
                RoyalMapNode tempNode = RoyalMapNodeManager.getInstance(troop.getWarId(),troop.getBattleField()).getMapNodeRead(troop.getToNodeId());
                if (RoyalBattleService.instance.isEnemy(userId, tempNode))
                    RoyalTroopService.instance.withdraw(troop);
            }
        }
    }

    /**
     * 退盟时,遣返所有已经驻防的友军
     */
    public void deportacionTroopsWhenLeaveAlliance(RoyalUserInfo userInfo) {
        Set<RoyalWarTroop> troops = Sets.newHashSet();
        RoyalWarNodeCity city = RoyalCityNodeService.instance.getCity(userInfo.getId());
        RoyalMapNode node = RoyalMapNodeManager.getInstance(city.getWarId(),city.getBattleField()).getMapNodeRead(RoyalCityNodeService.instance.getCityNode(userInfo.getId()));
        for (RoyalWarTroop troop : RoyalTroopService.instance.getDefendTroopList(node.getId(), city.getWarId(),node.getBattleField())) {
            if (RoyalBattleService.instance.isEnemy(troop.getUserId(), userInfo.getId(), troop.getWarId())) {
                troops.add(troop);
            }
        }
        for (RoyalWarTroop troopInfo : troops) {
            RoyalTroopService.instance.withdraw(troopInfo);
        }
    }

    public int getReforcementSoliderCountLeft(RoyalMapNode mapNode, RoyalWarTroop troopInfo) {
        int reforcementCapacity = getReforcementSoliderMaxCount(mapNode, troopInfo);
        int count = 0;
        for (RoyalWarTroop troop : RoyalTroopService.instance.getDefendTroopList(mapNode.getId(), mapNode.getWarId(),mapNode.getBattleField())) {
            if (mapNode.isCity() && troop.getUserId() == mapNode.getUserId()) {
                continue;
            }
            count += troop.getSoldierPop();
        }

        return reforcementCapacity - count;
    }

    public int getReforcementSoliderMaxCount(RoyalMapNode mapNode, RoyalWarTroop troopInfo) {
        int reforcementCapacity = 0;
        if (mapNode.getType() != null) {
            switch (mapNode.getType()) {
            case mapCity:
                WorldRoyalUser wu = WorldRoyalUserManager.getInstance().getUserRead(mapNode.getUserId());
                if (wu == null) {
                    LoggerService.error("getReforcementSoliderMaxCount in cityNode not found user, {} {}", mapNode.getId(), mapNode.getUserId());
                    reforcementCapacity = 0;
                } else {
                    reforcementCapacity = wu.getMaxReinforce();
                }
                break;
            case mapNpc9:
//                List<Long> userIds = Lists.newArrayList();
//                if (troopInfo != null) {
//                    userIds.add(troopInfo.getUserId());
//                }
//                userIds.addAll(mapNode.getDefendTroops().values());
//                for (long userId : userIds) {
//                    int count = RoyalRallyService.instance.getMaxRallySoldierCount(userId);
//                    if (count > reforcementCapacity) {
//                        reforcementCapacity = count;
//                    }
//                }
//                if (mapNode.getDefendTroops().isEmpty() && troopInfo != null) {
//                    reforcementCapacity = Math.max(troopInfo.getSoliderCount(), reforcementCapacity);
//                }
                break;
            default:
                break;
            }
        }
        return reforcementCapacity;
    }


    public void speedUpTroop(RoyalWarTroop troopInfo, int timeLeft, int marchTime) {
        long oldEndMarchTime = troopInfo.getEndMarchTime();
        troopInfo.setMarchTime(marchTime);
        troopInfo.setStartPosition(troopInfo.getCurrentPosition());
        troopInfo.setStartMarchTime(Time.nowLong());
        troopInfo.setEndMarchTime(troopInfo.getStartMarchTime() + timeLeft);
        RoyalTroopService.instance.update(troopInfo);
        RoyalMarchingTroop marchingTroop = RoyalMarchingTroopManager.getInstance(troopInfo.getWarId(),troopInfo.getBattleField()).getTroopWrite(troopInfo.getId());
        marchingTroop.setEndMarchTime(troopInfo.getEndMarchTime());
        marchingTroop.setMarchTime(marchTime);
        marchingTroop.addSpeedUpCount();
        marchingTroop.update();
        updateBattleOnSpeedUpMarching(troopInfo, oldEndMarchTime);
        updateTroopViewOnSpeedUpMarching(troopInfo);
        RoyalScheduleEventManager.instance.submit(new RoyalFinishMarchEvent(troopInfo.getUserId(), troopInfo.getId(), troopInfo.getToNodeId(), troopInfo.getTimeLeft(), troopInfo.getWarId(),troopInfo.getBattleField()));
    }

    public void updateTroopViewOnSpeedUpMarching(RoyalWarTroop troopInfo) {
        RoyalMapNode mapNode = null;
        if (troopInfo.isRallyTroop() && !RoyalTroopService.instance.isWithdraw(troopInfo)) {
            mapNode = RoyalMapNodeManager.getInstance(troopInfo.getWarId(),troopInfo.getBattleField()).getMapNodeRead(troopInfo.getRallyNodeId());
        } else {
            mapNode = RoyalMapNodeManager.getInstance(troopInfo.getWarId(),troopInfo.getBattleField()).getMapNodeRead(troopInfo.getToNodeId());
        }
        Set<Long> userIds = new HashSet<Long>();
        if (RoyalBattleService.instance.isEnemy(troopInfo, mapNode)) {
            WorldRoyalAlliance defendAlliance = WorldRoyalAllianceManager.getInstance().getMapNodeAlliance(mapNode);
            if (defendAlliance != null) {
                userIds.addAll(RoyalService.instance.findRoyalMemberIdList(defendAlliance.getId()));
            }
            WorldRoyalAlliance troopAlliance = WorldRoyalAllianceManager.getInstance().getTroopAlliance(troopInfo);
            if (troopAlliance != null) {
                userIds.addAll(RoyalService.instance.findRoyalMemberIdList(troopAlliance.getId()));
            }
        } else {
            WorldRoyalAlliance defendAlliance = WorldRoyalAllianceManager.getInstance().getMapNodeAlliance(mapNode);
            if (defendAlliance != null) {
                userIds.addAll(RoyalService.instance.findRoyalMemberIdList(defendAlliance.getId()));
            }
            for (WorldRoyalAlliance attackAlliance : RoyalAllianceBattleManager.getInstance(troopInfo.getWarId()).getAttackingAlliances(mapNode)) {
                userIds.addAll(RoyalService.instance.findRoyalMemberIdList(attackAlliance.getId()));
            }
        }
        userIds.add(troopInfo.getUserId());
        userIds.add(mapNode.getUserId());
        RoyalOptimizeManager.sendUpdateSpeedUpAllianceBattleTroopMessage(userIds, troopInfo);
    }

    private void updateBattleOnSpeedUpMarching(RoyalWarTroop troopInfo, long oldEndMarchTime) {
        RoyalMapNode node = RoyalMapNodeManager.getInstance(troopInfo.getWarId(),troopInfo.getBattleField()).getMapNodeRead(troopInfo.getToNodeId());
        if (node.isInBattle()) {
            RoyalBattle battle = WorldRoyalBattleManager.getInstance(node.getWarId(),node.getBattleField()).getBattleRead(node.getBattleId(),node.getBattleField());
            if (battle != null && !RoyalBattleService.instance.needWaitBattle(troopInfo, node)) {
                boolean fullData = oldEndMarchTime > battle.getFinishTime();
                RoyalBattleService.instance.addMarchingArmyToBattleWatcher(node, troopInfo.getId(), fullData);
            }
        }
    }

    public void returnStamina(RoyalWarTroop troopInfo) {
        if (troopInfo.getUsedStamina() > 0) {
            troopInfo.setUsedStamina(0);
            this.update(troopInfo);
        }
        if (troopInfo.getPetStamina() > 0) {
            troopInfo.setPetStamina(0);
            this.update(troopInfo);
        }
    }
    
    public void returnTroopItem(RoyalWarTroop troopInfo) {
    	RPCRWSyncReturnItem.Response response = new RPCRWSyncReturnItem.Response();
    	response.userItems = Lists.newArrayList();
    	for(Integer itemGid : troopInfo.getItemGids()) {
    		if(itemGid == GlobalType.itemRW3.id())
    			continue;
    		if(itemGid > 0) {
    			response.userItems.add(troopInfo.getUserId());
            	response.userItems.add((long)itemGid);
    		}
    	}
    	response.success = true;
    	WorldRoyalMessageManager.instance.sendToUser(troopInfo.getUserId(), response);
    }

}
