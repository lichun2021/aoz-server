package com.camelgames.doomsdayserver.battlefield;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.BattleFieldBuffType;
import com.camelgames.doomsdayserver.GameEnums.BattleType;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.battlefield.bean.BattleUnit;
import com.camelgames.doomsdayserver.battlefield.world.BattleFieldMapNode;
import com.camelgames.doomsdayserver.battlefield.world.BattleFieldMapNodeManager;
import com.camelgames.doomsdayserver.battlefield.world.BattleFieldMarch;
import com.camelgames.doomsdayserver.battlefield.world.BattleFieldMarchManager;
import com.camelgames.doomsdayserver.battlefield.world.BattleFieldNodeBattleWatcher;
import com.camelgames.doomsdayserver.battlefield.world.BattleFieldNodeBattleWatcherManager;
import com.camelgames.doomsdayserver.battlefield.world.BattlefieldNodeBattle;
import com.camelgames.doomsdayserver.battlefield.world.BattlefieldNodeBattleManager;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.AllianceWarMapNodeConfManager;
import com.camelgames.doomsdayserver.configs.AllianceWarNodeBuffConf;
import com.camelgames.doomsdayserver.configs.AllianceWarNodeConf;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleRetreatUser;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCBattleFight;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCWatchAlliBattle;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldEntityManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public abstract class DefaultBattleLogic implements BattleLogicInterface {

    WorldEntityManager worldEntityManager;

    public WorldEntityManager getWorldEntityManager() {
        return worldEntityManager;
    }

    public void setWorldEntityManager(WorldEntityManager worldEntityManager) {
        this.worldEntityManager = worldEntityManager;
    }

    public BattleFieldMapNodeManager getNodeManager() {
        return worldEntityManager.getProcessor(BattleFieldMapNode.class);
    }

    public BattleFieldMarchManager getMarchManager() {
        return worldEntityManager.getProcessor(BattleFieldMarch.class);
    }

    public BattlefieldNodeBattleManager getNodeBattleManager() {
        return worldEntityManager.getProcessor(BattlefieldNodeBattle.class);
    }

    public BattleFieldNodeBattleWatcherManager getNodeBattleWatcherManager() {
        return worldEntityManager.getProcessor(BattleFieldNodeBattleWatcher.class);
    }

    // 军队进入节点的事件
    protected abstract void onEnterNode(BattleFieldMapNode node, BattleUnit troop);

    // 获得行军时间
    protected abstract long getMarchTime(long userId, long fromNodeId, long targetNodeId, Map<Integer, Integer> soldiers, MarchType marchType);

    // 数据存储
    public abstract void updateTroopUnit(BattleUnit troopUnit);

    public abstract BattleTroopData buildBattleTroopData(BattlefieldNodeBattle battle, BattleFieldMapNode mapNode, BattleUnit troopInfo);

    // 获取troop数据
    public abstract BattleUnit getBattleUnit(Long trId);

    abstract public BattleUnit getBattleUnitByUserId(long firstAttackerId);

    protected abstract void headQurarterCapture(boolean isWin, BattleFieldMapNode node);

    public abstract ViewUserSimple createBattleDataUserView(BattleUnit troop);

    abstract protected void makeDefencersInBattle(BattleFieldMapNode node, BattlefieldNodeBattle battle);

    abstract public void loseTroop(BattleUnit troopInfo, BattleFieldMapNode mapNode);

    // ------------------buff相关----------------------------------
    // 撞到了炸弹
    protected abstract void onBuffBomb(BattleUnit troop, BattleFieldMapNode node);

    protected abstract void onNodeBuffHide(BattleFieldMapNode node);

    protected abstract void onNodeBuffShow(BattleFieldMapNode node);

    protected abstract void onAddUserBuff(int id, double effect, long userId, long nodeId, BattleUnit troop);

    // ----------------事件增加-----------------------------------------
    // 行军结束event
    abstract protected void submitMarchFinishEvent(BattleFieldMarch marchingTroop);

    protected abstract void submitBattleFinishEvent(BattlefieldNodeBattle battle, boolean quickFight);

    // ----------------数据广播-----------------------------------------
    // 行军开始需要发送的消息
    abstract protected void sendAddMarchMessage(BattleFieldMapNode mapNode, BattleUnit troopUnit);

    // 删除战斗中的节点的行军
    protected abstract void sendRemoveMarchFromNodeInBattle(BattleFieldMapNode toNode, BattleUnit troop);

    // 用户加入战斗
    protected abstract void sendUserJoinBattleMessage(BattleFieldMapNode node, BattleUnit troopUnit);

    // ----------------录像相关回调-----------------------------------------
    // 军队从节点离开
    protected abstract void replayLeaveNode(BattleFieldMapNode fromNode, BattleUnit troopUnit);

    // 当加入了一支部队到已有的战斗中
    protected abstract void replayJoinNewTroopToBattle(BattleFieldMapNode node, BattleUnit troopUnit);

    // 行军开始录像
    abstract protected void replayStartMarch(BattleFieldMarch marchingTroop, boolean create);

    // 战斗开始录像
    abstract protected void replayStartBattle(BattleFieldMapNode node, BattlefieldNodeBattle battle);

    // 创建removeReplay录像
    abstract protected void replayRemoveMarch(BattleUnit troop, BattleFieldMarch march);

    // 节点增加troop
    abstract protected void replayAddTroop(BattleFieldMapNode node, BattleUnit troop);

    protected abstract void replayRemoveTroop(BattleFieldMapNode node, long troopId);

    final public BattleUnit startMarchByTroopUnit(BattleUnit troopUnit) {
        getNodeManager().lockNodes(troopUnit.getFromNodeId(), troopUnit.getToNodeId());
        BattleFieldMapNode fromNode = getNodeManager().getWriteNode(troopUnit.getFromNodeId());
        if (fromNode == null) {
            LoggerService.debug("startMarchByTroopUnit troopId:{} node:{} is null", troopUnit.getBattleUnitId(), troopUnit.getFromNodeId());
            return null;
        }

        BattleFieldMarch marchingTroop = getMarchManager().getWriteTroop(troopUnit.getBattleUnitId());
        boolean create = marchingTroop == null;
        if (create) {
            marchingTroop = new BattleFieldMarch(troopUnit.getBattleUnitId(), troopUnit.getWarId(), troopUnit.getUserId());
        } else if (marchingTroop.isDeleted()) {
            marchingTroop.recreate();
        }

        marchingTroop.setEndMarchTime(troopUnit.getEndMarchTime());
        marchingTroop.setFrom(troopUnit.getFromNodeId());
        marchingTroop.setId(troopUnit.getBattleUnitId());
        marchingTroop.setMarchTime(troopUnit.getMarchTime());
        marchingTroop.setMarchType(troopUnit.getMarchType());
        marchingTroop.setTo(troopUnit.getToNodeId());
        marchingTroop.setUserId(troopUnit.getUserId());

        if (create) {
            marchingTroop.create();
        } else {
            marchingTroop.update();
            marchingTroop.needSync();
        }

        BattleFieldMapNode mapNode = getNodeManager().getWriteNode(troopUnit.getToNodeId());
        long troopId = troopUnit.getBattleUnitId();
        mapNode.addMarchTroop(troopId, troopUnit.getUserId());
        mapNode.update();

        long delay = marchingTroop.getEndMarchTime() - Time.nowLong();
        LoggerService.debug("start march userId:{},troopId:{},from:{},to:{},marchTime:{},leftTime:{},delayTme:{},endMarchTime:{},warId:{}",
                marchingTroop.getUserId(), marchingTroop.getId(), marchingTroop.getFrom(), marchingTroop.getTo(), troopUnit.getMarchTime(),
                troopUnit.getTimeLeft(), delay, marchingTroop.getEndMarchTime(), marchingTroop.getWarId());

        if (fromNode.getDefendTroops().containsKey(troopId)) {
            fromNode.removeDefencer(troopId);
            fromNode.update();

            fadeBuff(fromNode, troopUnit);
            replayLeaveNode(fromNode, troopUnit);
        }

        submitMarchFinishEvent(marchingTroop);
        sendAddMarchMessage(mapNode, troopUnit);
        if (marchingTroop.getMarchType() != MarchType.goHome && marchingTroop.getMarchType() != MarchType.battle_field_transport) {
            replayStartMarch(marchingTroop, create);
        }
        return troopUnit;
    }

    private void fadeBuff(BattleFieldMapNode fromNode, BattleUnit troopUnit) {
        if (troopUnit.getTransferBuffNode() == fromNode.getId()) {
            troopUnit.deleteBuff(BattleFieldBuffType.Tranfer);
            troopUnit.setTransferBuffNode(0);
            updateTroopUnit(troopUnit);
        }
    }

    @Override
    public BattleUnit startMarch(BattleUnit troopUnit, long fromNodeId, long targetNodeId, MarchType marchType) {
        LoggerService.trace("battlefield start march userId:{},troopId:{},fromNodeId:{},toNode:{},type:{}", troopUnit.getUserId(), troopUnit.getBattleUnitId(), fromNodeId, targetNodeId, marchType);
        troopUnit.setFromNodeId(fromNodeId);
        troopUnit.setToNodeId(targetNodeId);
        troopUnit.setMarchType(marchType);
        troopUnit.setStartMarchTime(Time.nowLong());
        troopUnit.setTroopStatus(TroopStatus.marching);
        long marchTime = 0;
        if (marchType == MarchType.goHome || marchType == MarchType.battle_field_transport) {
            marchTime = 0;
        } else {
            marchTime = getMarchTime(troopUnit.getUserId(), fromNodeId, targetNodeId, troopUnit.getSoldiers(), marchType);
        }
        troopUnit.setMarchTime(marchTime);
        troopUnit.setEndMarchTime(troopUnit.getStartMarchTime() + (long) (marchTime * (1 - troopUnit.getStartPostion())));
        updateTroopUnit(troopUnit);
        return startMarchByTroopUnit(troopUnit);
    }

    public void removeMarchFromNode(BattleFieldMapNode node, BattleUnit troop) {
        BattleFieldMarch march = getMarchManager().getWriteTroop(troop.getBattleUnitId());
        if (march != null) {
            march.delete();
        }
        node.removeMarching(troop.getBattleUnitId());
        node.update();

        if (troop.getMarchType() != MarchType.goHome && troop.getMarchType() != MarchType.battle_field_transport) {
            replayRemoveMarch(troop, march);
        }
    }

    @Override
    public void arriveNode(BattleUnit troop) {
        getNodeManager().lockNodes(troop.getToNodeId());
        BattleFieldMapNode node = getNodeManager().getWriteNode(troop.getToNodeId());
        if (node == null) {
            LoggerService.debug("arrive node is null nodeId:{},warId:{},userId:{}", troop.getToNodeId(), troop.getWarId(), troop.getUserId());
            return;
        }
        LoggerService.debug("arrive node userId:{},troopId:{},from:{},to:{},marchTime:{},endMarchTime:{},warId:{}", troop.getUserId(), troop.getBattleUnitId(),
                troop.getFromNodeId(), troop.getToNodeId(), troop.getMarchTime(), troop.getEndMarchTime(), troop.getWarId());

        troop.setWithdraw(false);
        updateTroopUnit(troop);
        removeMarchFromNode(node, troop);
        node.removeWaitingAttack(troop.getBattleUnitId());
        processBuff(troop, node);
        // troop撞了炸弹
        if (!troop.isValid()) {
            return;
        }

        if (!getNodeManager().isEnemy(node, troop.getUserId())) {
            if (node.isInBattle()) {
                joinBattle(node, troop);
            } else {
                enterNode(troop, node);
            }
        } else {
            // 敌方占领,开启战斗
            if (node.isInBattle()) {
                joinBattle(node, troop);
            } else {
                if (node.getDefendTroops().isEmpty()) {
                    // 如果大本营没有军队,则结算
                    enterNode(troop, node);
                } else {
                    startBattle(node, BattleType.allianceWar);
                    joinBattle(node, troop);
                }
            }
        }

    }

    public void enterNode(BattleUnit troop, BattleFieldMapNode node) {

        node.addDefendTroop(troop.getBattleUnitId(), troop.getUserId());
        node.update();
        node.needSync();
        //

        troop.setTroopStatus(TroopStatus.stay);
        troop.setMarchType(MarchType.defence);
        troop.setStartPosition(0);
        updateTroopUnit(troop);
        LoggerService.debug("enter node userId:{},troopId:{},from:{},to:{},marchTime:{},endMarchTime:{},warId:{},node:{}", troop.getUserId(),
                troop.getBattleUnitId(), troop.getFromNodeId(), troop.getToNodeId(), troop.getMarchTime(), troop.getEndMarchTime(), troop.getWarId(),
                node.getId());

        onEnterNode(node, troop);
        replayAddTroop(node, troop);
    }

    private void addBuffToTroop(BattleUnit troop, int typeInt, double effectVal, BattleFieldMapNode node) {
        long nodeId = node.getId();
        BattleFieldBuffType buffType = IdEnum.get(BattleFieldBuffType.class, typeInt);
        LoggerService.debug("addbuff to troop nodeId:{},userId:{},type:{},eff:{},troopId:{},warId:{}", nodeId, troop.getUserId(), typeInt, effectVal,
                troop.getBattleUnitId(), troop.getWarId());
        switch (buffType) {
        case Attack:
            troop.replaceBuff(typeInt, effectVal);
            onAddUserBuff(typeInt, effectVal, troop.getUserId(), nodeId, troop);
            updateTroopUnit(troop);
            break;
        case Bomb:
            onBuffBomb(troop, node);
            updateTroopUnit(troop);
            onAddUserBuff(typeInt, effectVal, troop.getUserId(), nodeId, troop);
            break;
        case Hp:
            troop.replaceBuff(typeInt, effectVal);
            updateTroopUnit(troop);
            onAddUserBuff(typeInt, effectVal, troop.getUserId(), nodeId, troop);
            break;
        case Tranfer:
            if (effectVal < 1) {
                effectVal = 1;
            }
            troop.replaceBuff(typeInt, effectVal);
            troop.setTransferBuffNode(node.getId());
            onAddUserBuff(typeInt, effectVal, troop.getUserId(), node.getId(), troop);
            updateTroopUnit(troop);
            break;
        default:
            break;
        }
    }

    protected void processBuff(BattleUnit troop, BattleFieldMapNode node) {
        if (troop.getUserId() == UserInfo.NPC_USER) {
            return;
        }
        // 如果节点有buff 进行buff处理
        if (node.hasValidBuffs()) {
            BattleFieldBuffType buffType = IdEnum.get(BattleFieldBuffType.class, node.getBuffType());
            int typeInt = node.getBuffType();
            double effectVal = node.getBuffValue();
            LoggerService.debug("processBuff nodeId:{},userId:{},type:{},eff:{},troopId:{},warId:{}", node.getId(), troop.getUserId(), typeInt, effectVal,
                    troop.getBattleUnitId(), troop.getWarId());

            switch (buffType) {
            case Random:
            case RandomBad:
            case RandomGood:
                AllianceWarNodeBuffConf newBuff = getRandomBuff((int) node.getBuffValue(), 1);
                addBuffToTroop(troop, newBuff.getType().id(), newBuff.getEffect(), node);
                break;
            default:
                addBuffToTroop(troop, typeInt, effectVal, node);
            }

            useBuff(node);
        }
    }

    public void tryToRefreshNodeBuff(BattleFieldMapNode node) {
        if (node == null) {
            return;
        }
        boolean success = node.tryToRefreshBuff();
        if (success) {
            node.update();
            onNodeBuffShow(node);
        }

    }

    public void useBuff(BattleFieldMapNode node) {
        node.useBuff();
        node.update();
        if (!node.hasValidBuffs()) {
            onNodeBuffHide(node);
        }
    }

    private AllianceWarNodeBuffConf getRandomBuff(int randomId, int count) {
        AllianceWarNodeBuffConf buff = AllianceWarMapNodeConfManager.instance.getRandomBuff(randomId, count);
        return buff;
    }

    @Override
    public BattlefieldNodeBattle startBattle(BattleFieldMapNode node, BattleType battleType) {
        long startTime = Time.nowLong();
        BattlefieldNodeBattle battle = node.createBattle();
        battle.setStartTime(startTime);
        battle.setInitRandomSeed((int) (startTime % (30 * 24 * 3600) + battle.hashCode()));
        battle.setCurrentBattleData(BattleProcessUtils.createInitBattleData(node, battle));
        battle.setFirstDefenderId(node.getFirstDefencer());
        battle.setType(battleType);
        battle.create();
        node.setInBattle(true);
        node.update();

        getNodeBattleWatcherManager().addBattleWatcher(battle.getId());

        replayStartBattle(node, battle);
        makeDefencersInBattle(node, battle);
        LoggerService.debug("battle {} started", battle.getId());
        return battle;
    }

    @Override
    public void joinBattle(BattleFieldMapNode node, BattleUnit troopUnit) {
        List<BattleUnit> troopList = Lists.newArrayList(troopUnit);
        joinBattle(node, troopList);
    }

    @Override
    public void joinBattle(BattleFieldMapNode node, List<? extends BattleUnit> troopList) {
        BattlefieldNodeBattle battle = getNodeBattleManager().getBattleWrite(node.getBattleId());
        boolean newTroopJoined = false;
        for (BattleUnit troop : troopList) {
            boolean canJoinBattle = battle.isFirstFight() || (troop.getEndMarchTime() < battle.getFinishTime());
            if (!canJoinBattle) {
                node.addWaitingAttackTroop(troop);
                node.update();
            } else {
                if (battle.getCurrentJoinedTroopIds().isEmpty() && troop.getEndMarchTime() > battle.getStartTime()) { // 修正到达时间有误差导致快速战斗无法获取进攻方部队的问题
                    LoggerService.debug("troop {} end march time < battle start time", troop.getUserId());
                    troop.setEndMarchTime(battle.getStartTime());
                    updateTroopUnit(troop);
                }
                troop.setTroopStatus(TroopStatus.battle);
                updateTroopUnit(troop);

                if (getNodeManager().isEnemy(node, troop.getUserId())) {
                    if (battle.getFirstAttackerId() == UserInfo.NO_USER) {
                        battle.setFirstAttackerId(troop.getUserId());
                        battle.setFirstAttackerTroopId(troop.getBattleUnitId());
                    } else {
                        // 首场战斗不下发消息
                        sendUserJoinBattleMessage(node, troop);
                    }

                    // 将troopInfo添加到attacking队列
                    node.addAttackingTroop(troop.getBattleUnitId(), troop.getUserId());
                    node.update();
                } else {
                    boolean addNew = node.addDefendTroop(troop.getBattleUnitId(), troop.getUserId());
                    if (addNew) {
                        replayJoinNewTroopToBattle(node, troop);
                    }
                    node.update();
                    node.needSync();
                }

                node.removeWaitingAttack(troop.getBattleUnitId());
                node.update();
                newTroopJoined = true;
            }
        }

        if (newTroopJoined) {
            battle.update();
            fight(battle);
        }

    }

    @Override
    public void withdraw(BattleUnit troop) {
        BattleFieldMapNode toNode = prepareWithdraw(troop);

        float currentPosition = troop.getCurrentPosition();
        LoggerService.debug("withdraw troop! startTime:{},endTime:{}, nowTime:{},currentPosition:{},troopId:{},userId:{},warId:{}", troop.getStartMarchTime(),
                troop.getEndMarchTime(), Time.nowLong(), troop.getCurrentPosition(), troop.getBattleUnitId(), troop.getUserId(), troop.getWarId());
        troop.setStartPosition(1 - currentPosition);
        startMarch(troop, toNode.getNodeId(), troop.getFromNodeId(), troop.getMarchType());
    }

    public BattleFieldMapNode prepareWithdraw(BattleUnit troop) {
        getNodeManager().lockNodes(troop.getFromNodeId(), troop.getToNodeId());
        if (troop.isWithdraw()) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError, "troop is withdraw userId:%s,toNode:%s", troop.getUserId(), troop.getToNodeId());
        }
        LoggerService.debug("prepareWithdraw  troopId:{} ,nodeId:{}, warId:{}", troop.getUserId(), troop.getFromNodeId(), troop.getWarId());

        Assertion.isTrue(canStartMarch(troop.getBattleUnitId(), troop.getToNodeId(), troop.getFromNodeId()), RPCErrorType.ErrorDataError, "userId:%s can not go node :%s from node:%s", troop
                .getUserId(), troop.getFromNodeId(), troop.getToNodeId());

        troop.setWithdraw(true);
        BattleFieldMapNode toNode = getNodeManager().getWriteNode(troop.getToNodeId());
        removeMarchFromNode(toNode, troop);
        toNode.removeWaitingAttack(troop.getBattleUnitId());
        toNode.removeAttacker(troop.getBattleUnitId());
        toNode.update();

        sendRemoveMarchFromNodeInBattle(toNode, troop);

        if (toNode.isInBattle()) {
            if (troop.getTroopStatus() == TroopStatus.battle) {
                LoggerService.debug("removeMarch-error troopId:{} is in battle mapNode:{},battleId:{}", troop.getUserId(), toNode.getNodeId(), toNode.getBattleId());
                throw RPCExceptions.unknow();
            }

            BattlefieldNodeBattle battle = getBattleWrite(toNode.getBattleId());
            if (battle.willJoin(troop.getBattleUnitId())) {
                LoggerService.debug("prepareWithdraw nodeId:{},battleId:{},troopId:{},warId:{}", toNode.getId(), toNode.getBattleId(), troop.getBattleUnitId(),
                        troop.getWarId());
                fight(battle);
            }
        }
        return toNode;
    }

    // 节点应该都处于锁定状态,否则判断可能出现脏数据
    public boolean canStartMarch(long troopId, long fromNodeId, long toNodeId) {
        boolean ret = true;
        if (fromNodeId == toNodeId) {
            LoggerService.error("withdraw error userId:{},fromNode:{} equals to toNode", troopId, fromNodeId);
            ret = false;
        }

        BattleFieldMapNode fromNode = getNodeManager().getWriteNode(fromNodeId);
        if (fromNode == null) {
            LoggerService.error("withdraw error userId:{}  fromNode:{} is null", troopId, fromNodeId);
            return false;
        }
        if (ret) {
            if (!fromNode.hasTroopId(troopId)) {
                LoggerService.error("withdraw error userId:{} not in fromNode:{}", troopId, fromNodeId);
                ret = false;
            }
        }

        if (ret) {
            if (fromNode.isInBattle()) {
                if (fromNode.inDefencingTroop(troopId) || fromNode.inAttackingTroop(troopId) || fromNode.inWaitingAttack(troopId)) {
                    LoggerService.error("withdraw error userId:{} not in fromNode:{}", troopId, fromNodeId);
                    ret = false;
                }
            }
        }
        return ret;
    }

    @Override
    public void speedUpTroop(BattleUnit troopInfo, long timeLeft, long marchTime) {
        BattleFieldMarch marchingTroop = getMarchManager().getWriteTroop(troopInfo.getBattleUnitId());
        if (marchingTroop == null) {
            LoggerService.error("speeduptroop error marching troop is null userId:{}", troopInfo.getUserId());
            return;
        }
        troopInfo.setMarchTime(marchTime);
        troopInfo.setStartMarchTime(Time.nowLong());
        troopInfo.setEndMarchTime(troopInfo.getStartMarchTime() + timeLeft);
        updateTroopUnit(troopInfo);
        LoggerService.debug("speedUpTroop userId:{},troopId:{},from:{},to:{},marchTime:{},endMarchTime:{},warId:{}", troopInfo.getUserId(),
                troopInfo.getBattleUnitId(), troopInfo.getFromNodeId(), troopInfo.getToNodeId(), troopInfo.getMarchTime(), troopInfo.getEndMarchTime(),
                troopInfo.getWarId());

        marchingTroop.setEndMarchTime(troopInfo.getEndMarchTime());
        marchingTroop.setMarchTime(marchTime);
        marchingTroop.update();
        marchingTroop.needSync();

        submitMarchFinishEvent(marchingTroop);
    }

    @Override
    public List<BattleTroopData> getArmyDataList(BattleFieldMapNode mapNode) {
        BattlefieldNodeBattle battle = getNodeBattleManager().getBattleWrite(mapNode.getBattleId());
        List<BattleTroopData> ret = new ArrayList<BattleTroopData>();
        List<BattleUnit> troopInfos = new ArrayList<BattleUnit>();
        LoggerService.debug("get army list, node {}, defence troop {},battleId:{},warId:{}",
                new Object[] { mapNode.getId(), JsonUtils.toString(mapNode.getDefendTroops()), mapNode.getBattleId(), mapNode.getAllianceWarId() });
        for (Entry<Long, Long> entry : mapNode.getDefendTroops().entrySet()) {
            BattleUnit troopUnit = getBattleUnit(entry.getKey());
            if (!battle.getCurrentJoinedTroopIds().contains(troopUnit.getBattleUnitId())) {
                troopInfos.add(troopUnit);
            }
        }

        GameUtility.randomSort(troopInfos);
        LoggerService.debug("get army list, node {}, marching troop {}, war id {}",
                new Object[] { mapNode.getId(), JsonUtils.toString(mapNode.getMarchingTroops()), mapNode.getAllianceWarId() });
        List<BattleUnit> marchingTroops = new ArrayList<BattleUnit>();
        for (long trId : mapNode.getMarchingTroops().keySet()) {
            BattleUnit troopUnit = getBattleUnit(trId);
            if (troopUnit != null && troopUnit.getToNodeId() != mapNode.getNodeId()) {
                LoggerService.debug("get army list error!node {}, marching troop id {}, fromNode {}, toNode{}, warId {} ", mapNode.getId(), trId,
                        troopUnit.getFromNodeId(), troopUnit.getToNodeId(), mapNode.getAllianceWarId());
            }
            marchingTroops.add(troopUnit);
        }

        Collections.sort(marchingTroops, new Comparator<BattleUnit>() {
            @Override
            public int compare(BattleUnit o1, BattleUnit o2) {
                return Long.compare(o1.getEndMarchTime(), o2.getEndMarchTime());
            }
        });

        for (BattleUnit troopInfo : marchingTroops) {
            if (!battle.getCurrentJoinedTroopIds().contains(troopInfo.getBattleUnitId())) {
                troopInfos.add(troopInfo);
            }
        }

        LoggerService.debug("get army list, node {}, attacking troop {}", new Object[] { mapNode.getId(), JsonUtils.toString(mapNode.getAttackTroops()) });
        for (Long trId : mapNode.getAttackTroops()) {
            if (!battle.getCurrentJoinedTroopIds().contains(trId)) {
                BattleUnit troopInfo = getBattleUnit(trId);
                troopInfos.add(troopInfo);
            }
        }

        for (BattleUnit troopInfo : troopInfos) {
            ret.add(buildBattleTroopData(battle, mapNode, troopInfo));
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

    protected BattleData createInitBattleData(BattleFieldMapNode mapNode, BattlefieldNodeBattle battle) {
        BattleData data = new BattleData();
        data.snapData.timeNotCounted = 0;
        data.snapData.itemId = 0;
        data.snapData.frameCount = 0;
        data.snapData.startTime = battle.getStartTime();
        data.id = battle.getId();
        data.maxWarriorInBattle = ConstantConfig.max_warrior_in_battle;
        return data;
    }

    private boolean checkQuickFight(BattlefieldNodeBattle battle, List<BattleTroopData> troopDataList) {
        BattleFieldMapNode mapNode = getNodeManager().getReadNode(battle.getNodeId());
        long attackerPower = 0;
        long defencerPower = 0;
        for (BattleTroopData troopData : troopDataList) {
            BattleUnit troopInfo = getBattleUnit(troopData.troopId);
            if (troopData.arriveTime <= battle.getStartTime()) {

                int power = WarriorConfManager.getInstance().getWarriorPowerByDouble(troopInfo.getFormationSoldiers());
                if (getNodeManager().isEnemy(mapNode, troopInfo.getUserId())) {
                    attackerPower += power;
                } else {
                    defencerPower += power;
                }
            }
        }
        return attackerPower > defencerPower * ConstantConfig.quick_fight_power_rate || defencerPower > attackerPower * ConstantConfig.quick_fight_power_rate;
    }

    public void fight(BattlefieldNodeBattle battle) {
        BattleFieldMapNode mapNode = getNodeManager().getWriteNode(battle.getNodeId());
        if (mapNode == null) {
            // 战场已经结束
            LoggerService.debug("battlefield is null nodeId:{}", battle.getNodeId());
            return;
        }
        if (!mapNode.isInBattle()) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError, "fight error nodeId:%s not in battle:%s", battle.getNodeId(), battle.getId());
        }
        List<BattleTroopData> joinedTroopData = battle.getCurrentJoinedTroopDataList();
        List<BattleTroopData> marchingTroopData = getArmyDataList(mapNode);
        List<BattleTroopData> troopDataList = new ArrayList<BattleTroopData>();
        troopDataList.addAll(joinedTroopData);
        troopDataList.addAll(marchingTroopData);
        BattleData battleData = createInitBattleData(mapNode, battle);
        battleData.marchingTroops = troopDataList;
        battleData.retreatUsers = battle.getRetreatUsers();
        battleData.attacker = battle.getFirstAttackerId();
        battleData.defender = battle.getFirstDefenderId();

        boolean firstFight = battle.getFinalBattleData() == null;
        //boolean quickFight = checkQuickFight(battle, troopDataList);
        boolean quickFight = false;
        
        if (firstFight) {
            battle.setQuickFight(quickFight);
            if (quickFight) {
                for (int i = troopDataList.size() - 1; i >= 0; i--) {
                    BattleTroopData troopDataItem = troopDataList.get(i);
                    if (troopDataItem.arriveTime > battle.getStartTime()) {
                        troopDataList.remove(i);
                    }
                }
            }
        }

        battleData.marchingTroops = troopDataList;
//        LoggerService.error("Fight BattleTroopData :{}" ,new Object[] {battleData.marchingTroops});
        battleData.setArmySourceId();
        int fightTime = (int) (Time.nowLong() - battle.getStartTime());
        RPCBattleFight.Response response = FightUtils.instance.fight(battleData, fightTime);
        battle.setTotalTime((response.totalTime));
        battle.setCurrentBattleData(response.battleData);
        battle.setFinalBattleData(response.finalBattleData);
        battle.update();

        for (long troopId : battle.getCurrentJoinedTroopIds()) {
            BattleUnit joinedTroop = getBattleUnit(troopId);
            if (joinedTroop == null) {
                LoggerService.debug("fight error troopId:{} is null ,nodeId:{},battleId:{}", troopId, battle.getId(), mapNode.getId());
                continue;
            }
            if (joinedTroop.getStatus() != TroopStatus.battle) {
                joinedTroop.setTroopStatus(TroopStatus.battle);
            }
            updateTroopUnit(joinedTroop);
        }
        

        submitBattleFinishEvent(battle, quickFight);
    }

    public BattleFieldMapNode getWriteNode(long nodeId) {
        return getNodeManager().getWriteNode(nodeId);
    }

    public boolean isEnemy(BattleFieldMapNode mapNode, long userId) {
        return getNodeManager().isEnemy(mapNode, userId);
    }

    public void lockNodes(Long... nodeIds) {
        getNodeManager().lockNodes(nodeIds);
    }
    

    public BattleFieldMarch getWriteTroop(long troopId) {
        return getMarchManager().getWriteTroop(troopId);
    }

    public void removeTroopFromNode(long nodeId, long troopId) {
        BattleFieldMapNode node = getWriteNode(nodeId);
        node.removeAttacker(troopId);
        boolean rmv = node.removeDefencer(troopId);
        node.removeMarching(troopId);
        node.removeAttacker(troopId);
        node.update();
        node.needSync();
        if (rmv) {
            replayRemoveTroop(node, troopId);
        }
    }

    public BattlefieldNodeBattle getBattleWrite(long battleId) {
        return getNodeBattleManager().getBattleWrite(battleId);
    }

    public BattleFieldMapNode getReadNode(long nodeId) {
        return getNodeManager().getReadNode(nodeId);
    }

    public BattleFieldMapNode addNodeToBattle(long warId, AllianceWarNodeConf nodeConf, int mapIndex) {
        BattleFieldMapNode node = getNodeManager().addNodeToBattle(warId, nodeConf, mapIndex);
        AllianceWarNodeBuffConf buffConf = AllianceWarMapNodeConfManager.instance.getNodeBuff(nodeConf);
        node.setNodeBuff(buffConf);
        return node;
    }

    public BattlefieldNodeBattle getBattleRead(long battleId) {
        return getNodeBattleManager().getBattleRead(battleId);
    }

    public void goHomeOnFailed(long userId, long trId) {
        BattleUnit troop = getBattleUnit(trId);
        if (troop == null) {
            LoggerService.debug("gohome error troop is null userId:{}", userId);
            return;
        }
        long homeNodeId = getHeadQuarterNode(userId, troop.getWarId());
        long toNodeId = troop.getToNodeId();
        lockNodes(homeNodeId, toNodeId);

        getNodeManager().lockNodes(troop.getFromNodeId(), troop.getToNodeId());
        if (troop.isWithdraw()) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError, "troop is withdraw userId:{},toNode:{}", troop.getUserId(), troop.getToNodeId());
        }

        canStartMarch(troop.getBattleUnitId(), troop.getToNodeId(), troop.getFromNodeId());

        troop.setWithdraw(false);
        BattleFieldMapNode toNode = getNodeManager().getWriteNode(troop.getToNodeId());
        removeMarchFromNode(toNode, troop);
        toNode.removeAttacker(troop.getBattleUnitId());
        toNode.update();

        startMarch(troop, toNodeId, homeNodeId, MarchType.goHome);

    }

    protected abstract long getHeadQuarterNode(long userId, long warId);

    public void addNodeBattleWatcherUser(long battleId, long userId) {
        getNodeBattleWatcherManager().addWatcher(userId, battleId);
    }

    public void removeNodeBattleWatcherUser(long battleId, long userId) {
        getNodeBattleWatcherManager().removeWatcher(battleId, userId);
    }

    public List<Long> getNodeBattleWatchers(long battleId) {
        List<Long> list = getNodeBattleWatcherManager().getNodeBattleWatchers(battleId);
        return list;
    }

    public void deleteBattleWatcher(long battleId) {
        getNodeBattleWatcherManager().removeAllBattleWatcher(battleId);
    }

    final public Map<Long, ViewUserSimple> getBattleUserList(BattleFieldMapNode mapNode) {
        BattlefieldNodeBattle battle = getBattleRead(mapNode.getBattleId());
        if (battle == null) {
            return new HashMap<Long, ViewUserSimple>();
        }
        List<BattleTroopData> armies = battle.getCurrentJoinedTroopDataList();
        Map<Long, ViewUserSimple> ret = new HashMap<Long, ViewUserSimple>();
        for (BattleTroopData army : armies) {
            ViewUserSimple view = null;
            view = createBattleDataUserView(getBattleUnit(army.troopId));
            ret.put(army.userId, view);
        }
        return ret;
    }

    public RPCWatchAlliBattle.Response watchBattle(long userId, BattleFieldMapNode mapNode) {
        BattlefieldNodeBattle battle = getBattleRead(mapNode.getBattleId());
        if (battle == null) {
            if (mapNode.isInBattle()) {
                mapNode = getWriteNode(mapNode.getId());
                if (mapNode.isInBattle()) {
                    mapNode.setInBattle(false);
                    mapNode.update();
                }
            }
            return null;
        }
        addNodeBattleWatcherUser(battle.getId(), userId);

        RPCWatchAlliBattle.Response ret = new RPCWatchAlliBattle.Response();
        ret.battleData = battle.getCurrentBattleData().copy();
//        ret.battleData.marchingTroops = getArmyDataList(mapNode);
        
//        LoggerService.error("Watch BattleTroopData :{}" ,new Object[] { ret.battleData.marchingTroops });
        ret.battleData.retreatUsers = new ArrayList<BattleRetreatUser>();
        for (BattleRetreatUser retreatedUser : battle.getRetreatUsers()) {
            if (!ret.battleData.retreatedUserSoldiers.containsKey(retreatedUser.userId)) {
                ret.battleData.retreatUsers.add(retreatedUser);
            }
        }

        ret.battleData.users = getBattleUserList(mapNode);
        ret.battleData.skipFrame = (int) (((Time.nowLong() - battle.getStartTime()) / ConstantConfig.battle_frame_time) - battle.getCurrentBattleData().snapData.frameCount);

        List<BattleTroopData> allTroopData = new ArrayList<BattleTroopData>();
        allTroopData.addAll(ret.battleData.joinedTroopDataList);
        allTroopData.addAll(ret.battleData.marchingTroops);
        
        ret.battleData.marchingTroops = allTroopData;

        ret.battleData.attacker = battle.getFirstAttackerId();
        ret.battleData.defender = battle.getFirstDefenderId();
        BattleUnit firstAttackTroop = getBattleUnitByUserId(battle.getFirstAttackerId());
        if (firstAttackTroop != null) {
            ret.battleData.alliBattleFirstAttackNodeId = BattleFieldMapNode.toNodeIndex(firstAttackTroop.getFromNodeId());
        }
        return ret;
    }

    public void submitDeleteBattle(BattlefieldNodeBattle battle) {
        if (battle != null) {
            LoggerService.debug("submitDeleteBattle battle:{}", battle.getId());
            long battleId = battle.getId();
            battle.delete();
            getNodeBattleWatcherManager().removeAllBattleWatcher(battleId);
        }
    }

    @Override
    final public void goHome(long userId, long battleUnitId) {
        BattleUnit troop = getBattleUnit(battleUnitId);
        if (troop == null) {
            LoggerService.debug("gohome error troop is null userId:{}", userId);
            return;
        }
        long homeNodeId = getHeadQuarterNode(userId, troop.getWarId());
        long toNode = troop.getToNodeId();
        lockNodes(homeNodeId, toNode);
        prepareWithdraw(troop);
        startMarch(troop, toNode, homeNodeId, MarchType.goHome);
    }

    final public void startWaitingAttack(BattleFieldMapNode mapNode) {
        if (!mapNode.getWaitingAttackMap().isEmpty()) {
            LoggerService.debug("process startWaitingAttack nodeId:{},troops:{},thread:{}", mapNode.getId(), JsonUtils.toString(mapNode.getWaitingAttackMap()), Thread.currentThread().getName());
            Map<Long, Long> troopMap = mapNode.getWaitingAttackMap();
            List<Long> allTroops = Lists.newArrayList(troopMap.keySet());
            for (long troopId : allTroops) {
                long troopUser = troopMap.get(troopId);
                if (!isEnemy(mapNode, troopUser)) {
                    BattleUnit troopInfo = getBattleUnit(troopId);
                    arriveNode(troopInfo);
                    mapNode.removeWaitingAttack(troopId);
                    mapNode.update();
                } else {
                    // 找到所有攻击者
                    List<BattleUnit> attackTroops = new ArrayList<BattleUnit>();
                    for (Long trId : allTroops) {
                        BattleUnit troopInfo = getBattleUnit(trId);
                        if (isEnemy(mapNode, troopInfo.getUserId())) {
                            attackTroops.add(troopInfo);
                        }
                    }

                    startBattle(mapNode, BattleType.allianceWar);
                    joinBattle(mapNode, attackTroops);
                    for (Long trId : allTroops) {
                        mapNode.removeWaitingAttack(trId);
                    }
                    mapNode.update();
                    break;
                }
            }
            LoggerService.debug("process startWaitingAttack-after nodeId:{},troops:{},thread:{},warId:{}", mapNode.getId(),
                    JsonUtils.toString(mapNode.getWaitingAttackMap()), Thread.currentThread().getName(), mapNode.getAllianceWarId());
        }

    }

}
