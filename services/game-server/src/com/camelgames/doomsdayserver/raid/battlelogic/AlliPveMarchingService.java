package com.camelgames.doomsdayserver.raid.battlelogic;

import java.util.HashMap;
import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.battlefield.DefaultBattleLogic;
import com.camelgames.doomsdayserver.battlefield.bean.BattleUnit;
import com.camelgames.doomsdayserver.battlefield.world.BattleFieldMapNode;
import com.camelgames.doomsdayserver.battlefield.world.BattleFieldMarch;
import com.camelgames.doomsdayserver.battlefield.world.BattlefieldNodeBattle;
import com.camelgames.doomsdayserver.bean.alliraid.AlliPveTroopInfo;
import com.camelgames.doomsdayserver.bean.alliraid.AllianceRaidArmy;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCAlliBattleAddMarchingTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCAlliBattleDeleteMarchingTroop;
import com.camelgames.doomsdayserver.raid.AlliancePveWarService;
import com.camelgames.doomsdayserver.raid.AllianceRaidArmyService;
import com.camelgames.doomsdayserver.service.AlliPveTroopService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;

public class AlliPveMarchingService {
    public static AlliPveMarchingService instance;
    GameStorageManager storageManager;
    DefaultBattleLogic battleLogic;

    public AlliPveMarchingService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public DefaultBattleLogic getBattleLogic() {
        return battleLogic;
    }

    public void setBattleLogic(DefaultBattleLogic battleLogic) {
        this.battleLogic = battleLogic;
    }

    public void goHomeOnFailed(long userId, long troopId) {
        battleLogic.goHomeOnFailed(userId, troopId);
    }



    public void deleteOldTroop(AlliPveTroopInfo userTroop) {
        LoggerService.trace("delete troop userId:{},warId:{}", userTroop.getUserId(), userTroop.getWarId());
        storageManager.delete(userTroop);

    }

    public void finishMarchEvent(long userId, long troopId) {
        BattleFieldMarch march = battleLogic.getWriteTroop(troopId);
        if (march == null) {
            return;
        }

        AlliPveTroopInfo troop = AlliPveTroopService.instance.getAlliPveTroop(troopId);
        if (troop == null) {
            LoggerService.error("finish march event troop is null userId:{}, troopId:{}", userId, troopId);
            return;
        }

        if (troop.getToNodeId() != march.getTo()) {
            LoggerService.error("finishMarchEvent data error troopInfo toNode:{},march toNode:{}", troop.getToNodeId(), march.getTo());
            // 当节点有战斗,战斗结算可能和军队到达产生竞争关系,这样会导致战斗先结束,然后军队到达
            return;
        }

        battleLogic.arriveNode(troop);
    }

    // 被击败军队变为无效
    public void loseTroop(BattleUnit unit, long nodeId) {
        AlliPveTroopInfo troop = (AlliPveTroopInfo) unit;

        // 从当前节点
        battleLogic.lockNodes(nodeId);
        long userId = troop.getUserId();

        LoggerService.debug("lose troop userId:{},toNode:{},fromNode:{},troopId:{}", troop.getUserId(), troop.getToNodeId(), troop.getFromNodeId(),troop.getId());
        // 从战斗节点删除用户军队
        BattleFieldMapNode toNode = battleLogic.getWriteNode(nodeId);
        battleLogic.removeTroopFromNode(nodeId, troop.getBattleUnitId());
        battleLogic.removeMarchFromNode(toNode, troop);

        if (unit.isNpc()) {
            AlliPveTroopService.instance.invalidNpcTroop(troop);
        } else {
            troop.setValid(false);
            long userHomeId = AlliancePveWarService.instance.getHeadQuarterNode(userId, troop.getWarId());
            troop.setFromNodeId(userHomeId);
            troop.setToNodeId(userHomeId);
            troop.setEndMarchTime(0);
            troop.clearBuffs();

            // 清空剩余士兵
            AllianceRaidArmy army = AllianceRaidArmyService.instance.getRaidArmy(userId);
            army.addGarrisonSoldier(troop.getSoldiers());
            AllianceRaidArmyService.instance.update(army);
            troop.setSoldiers(new HashMap<Integer, Integer>());
            troop.setFighterId(0);
            AlliPveTroopService.instance.update(troop);
        }
    }

    public void goOnMarching(AlliPveTroopInfo troop) {
        battleLogic.startMarchByTroopUnit(troop);
    }

    public void arriveNode(AlliPveTroopInfo troop) {
        battleLogic.arriveNode(troop);
    }

    public void sendAlliBattleAddTroopMessage(BattleFieldMapNode mapNode, AlliPveTroopInfo troopInfo) {
        if (mapNode.isInBattle()) {
            BattlefieldNodeBattle battle = battleLogic.getBattleRead(mapNode.getBattleId());
            List<Long> battleWatchers = battleLogic.getNodeBattleWatchers(mapNode.getBattleId());
            if (battleWatchers.size() > 0) {
                RPCAlliBattleAddMarchingTroop.Response addMarching = new RPCAlliBattleAddMarchingTroop.Response();
                addMarching.battleId = battle.getId();
                addMarching.marchingTroop = battleLogic.buildBattleTroopData(battle, mapNode, troopInfo);
                addMarching.success = true;
                for (Long wat : battleWatchers) {
                    WorldMessageManager.instance.send(wat, addMarching);
                }
            }
        }
    }

    public void sendInBattleRemoveTroop(BattleFieldMapNode node, BattleUnit troop) {
        if (node.isInBattle()) {
            BattlefieldNodeBattle battle = battleLogic.getBattleRead(node.getBattleId());
            List<Long> watchers = battleLogic.getNodeBattleWatchers(node.getBattleId());
            if (watchers.size() > 0) {
                RPCAlliBattleDeleteMarchingTroop.Response deleteMarching = new RPCAlliBattleDeleteMarchingTroop.Response();
                deleteMarching.battleId = battle.getId();
                deleteMarching.troopId = troop.getBattleUnitId();
                deleteMarching.success = true;
                for (Long wat : watchers) {
                    WorldMessageManager.instance.send(wat, deleteMarching);
                }
            }
        }
    }

    public void withdraw(Long userId) {
        AlliPveTroopInfo troop = AlliPveTroopService.instance.getAlliPveTroopByUser(userId);
        Assertion.notNull(troop, RPCErrorType.ErrorDataError, "userId troop is null %s", userId);
        battleLogic.lockNodes(troop.getFromNodeId(), troop.getToNodeId());
        if (troop.isWithdraw()) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError, "troop is withdraw userId:{},toNode:{}", userId, troop.getToNodeId());
        }
        BattleFieldMapNode fromNode = battleLogic.getWriteNode(troop.getFromNodeId());
        BattleFieldMapNode toNode = battleLogic.getWriteNode(troop.getToNodeId());

        Assertion
                .isTrue(fromNode != null && toNode != null, RPCErrorType.ErrorDataError, "allianceraid withdraw node null from:%s,to:%s,userId:%s", troop.getFromNodeId(), troop.getToNodeId(), userId);

        Assertion.isTrue(battleLogic.canStartMarch(troop.getId(), troop.getToNodeId(), troop.getFromNodeId()), RPCErrorType.ErrorDataError, "userId:%s can not go node :%s from node:%s", userId, troop
                .getFromNodeId(), troop.getToNodeId());

        battleLogic.prepareWithdraw(troop);

        float currentPosition = troop.getCurrentPosition();
        LoggerService.debug("startTime:{},endTime:{}, nowTime:{},currentPosition:{}", troop.getStartMarchTime(), troop.getEndMarchTime(), Time.nowLong(), troop.getCurrentPosition());
        troop.setStartPosition(1 - currentPosition);
        battleLogic.startMarch(troop, toNode.getNodeId(), troop.getFromNodeId(), troop.getMarchType());
    }

}
