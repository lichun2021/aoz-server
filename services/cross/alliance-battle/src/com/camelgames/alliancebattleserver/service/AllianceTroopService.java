package com.camelgames.alliancebattleserver.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.Assertion;
import com.camelgames.alliancebattleserver.GameStorageManager;
import com.camelgames.alliancebattleserver.bean.TroopInfo;
import com.camelgames.alliancebattleserver.configs.AllianceWarConfManager;
import com.camelgames.alliancebattleserver.schedule.AlliBattleFinishMarchingEvent;
import com.camelgames.alliancebattleserver.schedule.ScheduleEventManager;
import com.camelgames.alliancebattleserver.service.nodeoperator.NodeOperator;
import com.camelgames.alliancebattleserver.service.replay.AllianceWarReplayService;
import com.camelgames.alliancebattleserver.world.AllianceWarBattleWatcher;
import com.camelgames.alliancebattleserver.world.AllianceWarBattleWatcherManager;
import com.camelgames.alliancebattleserver.world.AllianceWarMapNode;
import com.camelgames.alliancebattleserver.world.AllianceWarMapNodeManager;
import com.camelgames.alliancebattleserver.world.AllianceWarMarch;
import com.camelgames.alliancebattleserver.world.AllianceWarMarchManager;
import com.camelgames.alliancebattleserver.world.NodeBattle;
import com.camelgames.alliancebattleserver.world.WorldAllianceWar;
import com.camelgames.alliancebattleserver.world.WorldAllianceWarManager;
import com.camelgames.alliancebattleserver.world.WorldMessage;
import com.camelgames.alliancebattleserver.world.WorldMessageManager;
import com.camelgames.alliancebattleserver.world.WorldNodeBattleManager;
import com.camelgames.alliancebattleserver.world.WorldWarUser;
import com.camelgames.doomsdayserver.GameEnums.BattleFieldPosition;
import com.camelgames.doomsdayserver.GameEnums.BattleType;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.battlefield.world.BattleFieldMapNode.BattleFieldNodeType;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.cross.bean.CrossUser;
import com.camelgames.doomsdayserver.cross.bean.CrossUserArmy;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleArmyData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCAlliBattleAddMarchingTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCAlliBattleDeleteMarchingTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUpdataData;
import com.camelgames.doomsdayserver.service.battle.TroopFormation;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;

public class AllianceTroopService {
    public static AllianceTroopService instance;
    GameStorageManager storageManager;

    public AllianceTroopService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public TroopInfo startMarch(TroopInfo troopInfo, long fromNodeId, long targetNodeId, MarchType marchType) {
        troopInfo.setFromNodeId(fromNodeId);
        troopInfo.setToNodeId(targetNodeId);
        troopInfo.setMarchType(marchType);
        troopInfo.setStartMarchTime(Time.nowLong());
        troopInfo.setStatus(TroopStatus.marching);
        long marchTime = 0;
        if (marchType == MarchType.goHome) {
            marchTime = 0;
        } else {
            marchTime = getMarchTime(troopInfo.getUserId(), fromNodeId, targetNodeId, troopInfo.getSoldiers(), marchType);
        }
        troopInfo.setMarchTime(marchTime);

        troopInfo.setEndMarchTime(troopInfo.getStartMarchTime() + (long) (marchTime * (1 - troopInfo.getStartPostion())));
        this.update(troopInfo);
        startMarch(troopInfo);
        return troopInfo;
    }

    private long getMarchTime(long userId, long fromNodeId, long targetNodeId, Map<Integer, Integer> soldiers, MarchType marchType) {
        float marchSpeed = Float.MAX_VALUE;
        for (int type : soldiers.keySet()) {
            WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(type);
            if (conf.getMoveSpeed() < marchSpeed) {
                marchSpeed = conf.getMoveSpeed();
            }
        }
        float addRate = 0;
        marchSpeed /= GlobalConf.instance.getMarchTimeSpeedRatio();
        addRate += BattleUserService.instance.getUserEffectValue(userId, TechEffectType.pveMarchSpeed) / ConstantConfig.base_percent_value;
        marchSpeed *= (1 + addRate);

        AllianceWarMapNode mapNode = AllianceWarMapNodeManager.instance.getReadNode(targetNodeId);
        WorldAllianceWar war = WorldAllianceWarManager.instance.getWarRead(mapNode.getAllianceWarId());
        double distance = AllianceWarConfManager.instance.distance(fromNodeId, targetNodeId, war.getMapIndex());

        long marchTime = (long) ((10 + Math.ceil(distance / marchSpeed)) * Time.Second);
        return marchTime;

    }

    private void startMarch(TroopInfo troop) {
        AllianceWarMapNodeManager.instance.lockNodes(troop.getFromNodeId(), troop.getToNodeId());
        AllianceWarMapNode mapNode = AllianceWarMapNodeManager.instance.getWriteNode(troop.getToNodeId());
        if (mapNode == null) {
            LoggerService.debug("startMarch userId:{}, node:{} is null ", troop.getUserId(), troop.getToNodeId());
            return;
        }

        AllianceWarMarch marchingTroop = AllianceWarMarchManager.instance.getWriteTroop(troop.getUserId());
        boolean create = marchingTroop == null;
        if (create) {
            marchingTroop = new AllianceWarMarch(troop.getUserId(), troop.getWarId());
        } else if (marchingTroop.isDeleted()) {
            marchingTroop.recreate();
        }

        marchingTroop.setEndMarchTime(troop.getEndMarchTime());
        marchingTroop.setFrom(troop.getFromNodeId());
        marchingTroop.setId(troop.getUserId());
        marchingTroop.setMarchTime(troop.getMarchTime());
        marchingTroop.setMarchType(troop.getMarchType());
        marchingTroop.setTo(troop.getToNodeId());
        marchingTroop.setUserId(troop.getUserId());
        if (create) {
            marchingTroop.create();
            if (marchingTroop.getMarchType() != MarchType.goHome) {
                ViewAlliBattleUpdataData message = ViewService.instance.createAddMarchMessage(marchingTroop);
                AllianceWarReplayService.instance.createMessage(message, troop.getWarId());
            }
        } else {
            updateAllianceWarMarch(marchingTroop);
        }

        AllianceWarMapNode fromNode = AllianceWarMapNodeManager.instance.getWriteNode(troop.getFromNodeId());
        NodeOperator toNodeOperator = NodeOperator.getOperatorByType(mapNode.getBattleFieldNodeType());
        toNodeOperator.addMarchTroop(mapNode, marchingTroop);

        long delay = marchingTroop.getEndMarchTime() - Time.nowLong();
        LoggerService.debug("start march userId:{},from:{},to:{},marchTime:{},leftTime:{},delayTme:{},endMarchTime:{}", marchingTroop.getUserId(), marchingTroop.getFrom(), marchingTroop.getTo(),
                troop.getMarchTime(), troop.getTimeLeft(), delay, marchingTroop.getEndMarchTime());
        NodeOperator fromOperator = NodeOperator.getOperatorByType(fromNode.getBattleFieldNodeType());
        fromOperator.leaveMapNode(fromNode, marchingTroop.getUserId());

        if (delay <= 0) {
            ScheduleEventManager.instance.submit(new AlliBattleFinishMarchingEvent(troop.getUserId(), troop.getToNodeId(), troop.getFromNodeId(), 0));
        } else {
            ScheduleEventManager.instance.submit(new AlliBattleFinishMarchingEvent(troop.getUserId(), troop.getToNodeId(), troop.getFromNodeId(), delay));
        }
    }

    public void arriveNode(TroopInfo troop) {
        AllianceWarMapNodeManager.instance.lockNodes(troop.getToNodeId());
        AllianceWarMapNode node = AllianceWarMapNodeManager.instance.getWriteNode(troop.getToNodeId());
        if (node == null) {
            LoggerService.debug("arriveNode troopId:{},nodeId:{} is null", troop.getUserId(), troop.getToNodeId());
            return;
        }
        BattleFieldNodeType type = node.getBattleFieldNodeType();
        NodeOperator operator = NodeOperator.getOperatorByType(type);
        operator.arriveNode(node, troop);

        if (!NodeOperator.isEnemy(node, troop.getUserId())) {
            if (node.isInBattle()) {
                AllianceWarBattleService.instance.joinBattle(node, troop);
            } else {
                operator.enterNode(node, troop);
            }
        } else {
            // 敌方占领,开启战斗
            if (node.isInBattle()) {
                AllianceWarBattleService.instance.joinBattle(node, troop);
            } else {
                if (node.getDefendTroops().isEmpty()) {
                    // 如果大本营没有军队,则结算
                    operator.enterNode(node, troop);
                } else {
                    AllianceWarBattleService.instance.startBattle(node, BattleType.allianceWar);
                    AllianceWarBattleService.instance.joinBattle(node, troop);
                }
            }
        }
    }

    // 节点应该都处于锁定状态,否则判断可能出现脏数据
    public boolean canStartMarch(long userId, long fromNodeId, long toNodeId) {
        boolean ret = true;
        if (fromNodeId == toNodeId) {
            LoggerService.debug("withdraw error userId:{},fromNode:{} equals to toNode", userId, fromNodeId);
            ret = false;
        }

        AllianceWarMapNode fromNode = AllianceWarMapNodeManager.instance.getWriteNode(fromNodeId);
        AllianceWarMapNode toNode = AllianceWarMapNodeManager.instance.getWriteNode(toNodeId);
        if (fromNode == null || toNode == null) {
            LoggerService.debug("canStartMarch  userId:{} fromNode:{} is null {} ,toNodeId:{} is null {} ", userId, fromNodeId, toNodeId, fromNode == null, toNode == null);
            ret = false;
        }

        if (ret) {
            if (!fromNode.hasTroopUser(userId)) {
                LoggerService.debug("withdraw error userId:{} not in fromNode:{}", userId, fromNodeId);
                ret = false;
            }
        }

        if (ret) {
            if (fromNode.isInBattle()) {
                if (fromNode.inDefencingTroop(userId) || fromNode.inAttackingTroop(userId) || fromNode.inWaitingAttackTroop(userId)) {
                    LoggerService.debug("withdraw error userId:{} in fromNode:{} in battle  alltroops {} ", userId, fromNodeId, fromNode.getAllTroopsForLog());
                    ret = false;
                }
            }
        }

        return ret;
    }

    public void withdraw(long userId) {
        TroopInfo troop = AllianceTroopService.instance.getTroopInfoByUserId(userId);
        AllianceWarMapNodeManager.instance.lockNodes(troop.getFromNodeId(), troop.getToNodeId());
        if (troop.isWithdraw()) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError, "troop is withdraw userId:%s,toNode:%s", userId, troop.getToNodeId());
        }

        Assertion.isTrue(canStartMarch(userId, troop.getToNodeId(), troop.getFromNodeId()), RPCErrorType.ErrorDataError, "userId:%s can not go node :%s from node:%s", userId, troop.getFromNodeId(),
                troop.getToNodeId());

        troop.setWithdraw(true);
        AllianceWarMapNode toNode = AllianceWarMapNodeManager.instance.getWriteNode(troop.getToNodeId());
        NodeOperator operatorByType = NodeOperator.getOperatorByType(toNode.getBattleFieldNodeType());
        operatorByType.withdraw(toNode, troop);

        float currentPosition = troop.getCurrentPosition();
        LoggerService
                .debug("startTime:{},endTime:{}, nowTime:{},currentPosition:{},troopId:{}", troop.getStartMarchTime(), troop.getEndMarchTime(), Time.nowLong(), troop.getCurrentPosition(), userId);
        troop.setStartPosition(1 - currentPosition);
        troop = startMarch(troop, toNode.getNodeId(), troop.getFromNodeId(), troop.getMarchType());
    }

    public void goHome(long userId) {
        TroopInfo troop = getTroopInfoByUserId(userId);
        if (troop == null) {
            LoggerService.debug("gohome error troop is null userId:{}", userId);
            return;
        }
        long homeNodeId = getHeadQuarterNode(userId);
        long toNode = troop.getToNodeId();
        AllianceWarMapNodeManager.instance.lockNodes(homeNodeId, toNode);
        Assertion.isTrue(canStartMarch(userId, toNode, homeNodeId), RPCErrorType.ErrorDataError, "userId:%s can not go home from node :%s", userId, toNode);

        AllianceWarMapNode currentToNode = AllianceWarMapNodeManager.instance.getWriteNode(toNode);
        NodeOperator.getOperatorByType(currentToNode.getBattleFieldNodeType()).withdraw(currentToNode, troop);
        LoggerService.debug("user:{} go home from:{}", userId, toNode);
        troop = startMarch(troop, toNode, homeNodeId, MarchType.goHome);
    }

    public long getHeadQuarterNode(long userId) {
        CrossUser user = BattleUserService.instance.getUser(userId);
        long allianceId = user.getAllianceId();

        WorldAllianceWar allianceWar = WorldAllianceWarManager.instance.getAllianceCurrentWar(allianceId);
        int headQuarterIndex = AllianceWarConfManager.instance.getAttackHeadQuarterIndex(allianceWar.getMapIndex());
        if (allianceWar.getDefenceAllianceId() == allianceId) {
            headQuarterIndex = AllianceWarConfManager.instance.getDefenceHeadQuarterIndex(allianceWar.getMapIndex());
        }
        return AllianceWarMapNode.toId(allianceWar.getId(), headQuarterIndex);
    }

    public void goOnMarching(TroopInfo troop) {
        startMarch(troop);
    }

    public void goOnBattle(TroopInfo troop) {
        startMarch(troop);
    }

    public void update(TroopInfo troop) {
        storageManager.update(troop);
        WorldMessageManager.instance.getAlliBattleUpdateUser(troop.getUserId()).usertroops = ViewService.instance.createUserTroopView(troop);
    }

    public void updateTroopStatus(long userId, TroopStatus status) {
        TroopInfo troop = getTroopInfoByUserId(userId);
        troop.setStatus(status);
        update(troop);
    }

    public TroopInfo getTroopInfoByUserId(long userId) {
        return storageManager.get(TroopInfo.class, userId);
    }

    public TroopInfo createTroop(CrossUser user, long currentWarId) {
        TroopInfo troop = new TroopInfo();
        troop.setUserId(user.getId());
        troop.setCurrentWarId(currentWarId);
        WorldAllianceWar war = WorldAllianceWarManager.instance.getWarRead(currentWarId);
        long userHeadQuarterId = AllianceWarService.instance.getUserHeaderQuarter(war, user.getAllianceId());
        Assertion.isTrue(userHeadQuarterId > 0, RPCErrorType.ErrorAllianceBattleServerMaintain, "userId:%s,allianceId:%s,currentWarId:%s headQuarter error", user.getId(), user.getAllianceId());
        troop.setCurrentHomeNode(userHeadQuarterId);
        troop.setCurrentWarId(currentWarId);
        storageManager.create(troop);
        WorldMessageManager.instance.getAlliBattleUpdateUser(troop.getUserId()).usertroops = ViewService.instance.createUserTroopView(troop);
        return troop;
    }

    public void speedUpTroop(TroopInfo troopInfo, long timeLeft, long marchTime) {
        AllianceWarMarch marchingTroop = AllianceWarMarchManager.instance.getWriteTroop(troopInfo.getUserId());
        Assertion.notNull(marchingTroop, RPCErrorType.ErrorDataError, "speeduptroop error marching troop is null userId:%s", troopInfo.getUserId());

        troopInfo.setMarchTime(marchTime);
        troopInfo.setStartMarchTime(Time.nowLong());
        troopInfo.setEndMarchTime(troopInfo.getStartMarchTime() + timeLeft);
        update(troopInfo);

        marchingTroop.setEndMarchTime(troopInfo.getEndMarchTime());
        marchingTroop.setMarchTime(marchTime);
        marchingTroop.setSpeedUp();
        updateAllianceWarMarch(marchingTroop);

        ScheduleEventManager.instance.submit(new AlliBattleFinishMarchingEvent(troopInfo.getUserId(), troopInfo.getToNodeId(), troopInfo.getFromNodeId(), troopInfo.getTimeLeft()));
    }

    protected void updateAllianceWarMarch(AllianceWarMarch marchingTroop) {
        marchingTroop.update();
        marchingTroop.needSync();
        if (marchingTroop.getMarchType() != MarchType.goHome) {
            ViewAlliBattleUpdataData message = ViewService.instance.createUpdateMarchMessage(marchingTroop);
            AllianceWarReplayService.instance.createMessage(message, marchingTroop.getWarId());
        }
    }

    public void deleteOldTroop(TroopInfo userTroop) {
        LoggerService.trace("delete troop userId:{},warId:{}", userTroop.getUserId(), userTroop.getWarId());
        storageManager.delete(userTroop);

    }

    public void finishMarchEvent(long userId) {
        AllianceWarMarch march = AllianceWarMarchManager.instance.getWriteTroop(userId);
        if (march == null) {
            return;
        }

        TroopInfo troop = getTroopInfoByUserId(userId);
        if (troop == null) {
            LoggerService.debug("finish march event troop is null userId:{},warId:{}", userId, march.getWarId());
            return;
        }

        if (!troop.isValid()) {
            // 如果troop此时已经失效
            // finishMarchEvent发送在快速战斗之后,导致troop已经被打回家了
            LoggerService.debug("finish march event troop  is invalid userId:{},warId:{}", userId, march.getWarId());
            return;
        }

        if (troop.getToNodeId() != march.getTo()) {
            LoggerService.error("finishMarchEvent data error troopInfo:{} toNode:{},march toNode:{}", troop.getUserId(), troop.getToNodeId(), march.getTo());
            throw RPCExceptions.unknow();
        }

        arriveNode(troop);
    }

    public BattleTroopData buildBattleTroopData(NodeBattle battle, AllianceWarMapNode mapNode, TroopInfo troopInfo) {
        int armyId = getArmyId(battle.getCurrentBattleData(), troopInfo);
        int arrivedFrame = (int) Math.max(0, ((troopInfo.getEndMarchTime() - battle.getStartTime()) / ConstantConfig.battle_frame_time));
        TroopFormation formation = new TroopFormation(troopInfo.getUserId(), troopInfo.getSoldiers());
        WorldWarUser user = CacheService.instance.getUser(troopInfo.getUserId());
        BattleTroopData troopData = new BattleTroopData();
        troopData.troopId = troopInfo.getUserId();
        troopData.userId = troopInfo.getUserId();
        troopData.userView = ViewService.instance.createBattleUserView(troopInfo.getUserId(), troopInfo.getUserId());
        troopData.armyId = armyId;
        troopData.armySourceId = user.getAllianceId();
        troopData.arriveTime = troopInfo.getEndMarchTime();
        troopData.arriveFrame = arrivedFrame;
        boolean isEnemy = NodeOperator.isEnemy(mapNode, troopInfo.getUserId());
        troopData.isAttack = isEnemy;
        BattleFieldPosition pos = isEnemy ? BattleFieldPosition.bottom : BattleFieldPosition.top;
        formation.buildData(troopData, pos);
        return troopData;
    }

    private int getArmyId(BattleData initBattleData, TroopInfo troopInfo) {
        WorldWarUser user = CacheService.instance.getUser(troopInfo.getUserId());
        int armyId = -1;
        for (BattleArmyData armyData : initBattleData.snapData.armies) {
            if (armyData.getSourceId() == user.getAllianceId()) {
                armyId = armyData.getId();
                break;
            }
        }
        return armyId;
    }

    public void sendBattleEngineDeleteMarchingData(AllianceWarMapNode node, TroopInfo troop) {
        if (node.isInBattle()) {
            NodeBattle battle = WorldNodeBattleManager.instance.getBattleRead(node.getBattleId());
            AllianceWarBattleWatcher watcher = AllianceWarBattleWatcherManager.instance.getBattleWatcherRead(battle.getId());
            if (watcher != null) {
                if (watcher.getWatcherIds().size() > 0) {
                    RPCAlliBattleDeleteMarchingTroop.Response deleteMarching = new RPCAlliBattleDeleteMarchingTroop.Response();
                    deleteMarching.battleId = battle.getId();
                    deleteMarching.troopId = troop.getUserId();
                    deleteMarching.success = true;
                    List<Long> watchers = new ArrayList<Long>(watcher.getWatcherIds());
                    WorldMessage message = new WorldMessage(deleteMarching, node.getAllianceWarId());
                    message.setWatchers(watchers);
                    WorldMessageManager.instance.send(message);
                }
            } else {
                LoggerService.debug("sendInBattleRemoveTroop error no watchers battleId:{},nodeId:{}", node.getBattleId(), node.getId());
            }
        }
    }

    // 被击败军队变为无效
    public void loseTroop(TroopInfo troop, long nodeId) {
        // 从当前节点
        AllianceWarMapNodeManager.instance.lockNodes(nodeId);
        long userId = troop.getUserId();

        LoggerService.debug("lose troop userId:{},toNode:{},fromNode:{},currenthome:{}", troop.getUserId(), troop.getToNodeId(), troop.getFromNodeId(), troop.getCurrentHomeNode());
        troop.setValid(false);
        long userHomeId = getHeadQuarterNode(userId);
        troop.setFromNodeId(userHomeId);
        troop.setToNodeId(userHomeId);
        troop.setCurrentHomeNode(userHomeId);
        troop.setEndMarchTime(0);
        // 清空剩余士兵
        CrossUserArmy army = BattleUserService.instance.getUserArmy(userId);
        army.addGarrisonSoldier(troop.getSoldier());

        // 从战斗节点删除用户军队
        AllianceWarMapNode toNode = AllianceWarMapNodeManager.instance.getWriteNode(nodeId);

        NodeOperator.removeUserFromNode(toNode, troop.getUserId());

        BattleUserService.instance.updateUserArmy(army);
        troop.setSoldiers(new HashMap<Integer, Integer>());

        update(troop);
    }

    public void sendAlliBattleAddTroopMessage(AllianceWarMapNode mapNode, TroopInfo troopInfo) {
        if (mapNode.isInBattle()) {
            NodeBattle battle = WorldNodeBattleManager.instance.getBattleRead(mapNode.getBattleId());
            AllianceWarBattleWatcher watcher = AllianceWarBattleWatcherManager.instance.getBattleWatcherRead(battle.getId());
            if (watcher != null) {
                if (watcher.getWatcherIds().size() > 0) {
                    RPCAlliBattleAddMarchingTroop.Response addMarching = new RPCAlliBattleAddMarchingTroop.Response();
                    addMarching.battleId = battle.getId();
                    addMarching.marchingTroop = AllianceTroopService.instance.buildBattleTroopData(battle, mapNode, troopInfo);
                    addMarching.success = true;
                    List<Long> watchers = new ArrayList<Long>(watcher.getWatcherIds());
                    WorldMessage message = new WorldMessage(addMarching, mapNode.getAllianceWarId());
                    message.setWatchers(watchers);
                    WorldMessageManager.instance.send(message);
                    LoggerService.debug("sendAlliBattleAddTroopMessage battle:{},troop:{},watcher:{},marchTroop:{}", mapNode.getBattleId(), troopInfo.getUserId(), JsonUtils.toString(watchers),
                            addMarching.marchingTroop);
                }
            } else {
                LoggerService.debug("sendAlliBattleAddTroopMessage error no watchers battleId:{},nodeId:{}", mapNode.getBattleId(), mapNode.getId());
            }

            WorldNodeBattleManager.instance.setWatchBattleCache(battle.getId(), null);
        }
    }

}
