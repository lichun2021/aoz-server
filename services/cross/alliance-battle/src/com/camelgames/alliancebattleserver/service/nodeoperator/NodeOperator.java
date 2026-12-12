package com.camelgames.alliancebattleserver.service.nodeoperator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.alliancebattleserver.bean.TroopInfo;
import com.camelgames.alliancebattleserver.configs.AllianceWarConfManager;
import com.camelgames.alliancebattleserver.service.AllianceTroopService;
import com.camelgames.alliancebattleserver.service.AllianceWarBattleService;
import com.camelgames.alliancebattleserver.service.AllianceWarService;
import com.camelgames.alliancebattleserver.service.BattleUserService;
import com.camelgames.alliancebattleserver.service.CacheService;
import com.camelgames.alliancebattleserver.service.LoggerService;
import com.camelgames.alliancebattleserver.service.ViewService;
import com.camelgames.alliancebattleserver.service.battle.BattleResult;
import com.camelgames.alliancebattleserver.service.replay.AllianceWarReplayService;
import com.camelgames.alliancebattleserver.world.AllianceWarMapNode;
import com.camelgames.alliancebattleserver.world.AllianceWarMapNodeManager;
import com.camelgames.alliancebattleserver.world.AllianceWarMarch;
import com.camelgames.alliancebattleserver.world.AllianceWarMarchManager;
import com.camelgames.alliancebattleserver.world.NodeBattle;
import com.camelgames.alliancebattleserver.world.WorldAllianceWar;
import com.camelgames.alliancebattleserver.world.WorldAllianceWarManager;
import com.camelgames.alliancebattleserver.world.WorldNodeBattleManager;
import com.camelgames.alliancebattleserver.world.WorldWarUser;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.battlefield.world.BattleFieldMapNode.BattleFieldNodeType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.cross.bean.CrossUser;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUpdataData;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;

public abstract class NodeOperator {

    public abstract void enterNode(AllianceWarMapNode node, TroopInfo troop);

    public static NodeOperator getOperatorByType(BattleFieldNodeType type) {

        switch (type) {
        case AlliWarHeadquarters:
            return HeadQuarterOperator.instance;
        case AlliWarTower:
            return TowerOperator.instance;
        default:
            return null;
        }

    }

    public static boolean lockRelateNodes(long nodeId) {
        long startTime = Time.nowLong();
        AllianceWarMapNode node = AllianceWarMapNodeManager.instance.getReadNode(nodeId);
        if (node == null) {
            LoggerService.debug("lockRelateNodes-error nodeId:{} is null", nodeId);
            return false;
        }
        List<Long> allNodeTroops = node.getAllTroops();
        List<Long> lockNodes = new ArrayList<Long>();
        lockNodes.add(nodeId);

        if (allNodeTroops.size() > 0) {
            Map<Long, TroopInfo> troopMap = AllianceWarService.instance.getTroopMap(node.getAllianceWarId());
            for (Long troop : allNodeTroops) {
                TroopInfo troopInfo = troopMap.get(troop);
                if (troopInfo != null) {
                    lockNodes.add(troopInfo.getFromNodeId());
                    lockNodes.add(troopInfo.getToNodeId());
                }
            }
        }
        LoggerService.debug("lockRelateNodes nodeId{} useTime:{}", nodeId, Time.nowLong() - startTime);
        AllianceWarMapNodeManager.instance.lockNodes(lockNodes.toArray(new Long[0]));
        AllianceWarMapNode writeNode = AllianceWarMapNodeManager.instance.getWriteNode(nodeId);
        return writeNode != null;

    }

    public static boolean isEnemy(AllianceWarMapNode node, long userId) {
        if (node.getBattleFieldNodeType() == BattleFieldNodeType.AlliWarHeadquarters) {
            WorldAllianceWar war = WorldAllianceWarManager.instance.getWarRead(node.getAllianceWarId());
            WorldWarUser cacheUser = CacheService.instance.getUser(userId);
            int attackHeaderIndex = AllianceWarConfManager.instance.getAttackHeadQuarterIndex(war.getMapIndex());
            int defenceHeaderIndex = AllianceWarConfManager.instance.getDefenceHeadQuarterIndex(war.getMapIndex());
            boolean isEnemy = false;
            if (war.getAttackAllianceId() == cacheUser.getAllianceId()) {
                // 进攻方
                isEnemy = node.getConfIndex() != attackHeaderIndex;
            } else {
                isEnemy = node.getConfIndex() != defenceHeaderIndex;
            }
            return isEnemy;
        } else {
            long firstDefencerId = node.getFirstDefencer();
            if (firstDefencerId == UserInfo.NO_USER) {
                return false;
            } else {
                CrossUser defenceUser = BattleUserService.instance.getUser(firstDefencerId);
                CrossUser newUser = BattleUserService.instance.getUser(userId);
                return Long.compare(defenceUser.getAllianceId(), newUser.getAllianceId()) != 0;
            }
        }
    }

    public List<BattleTroopData> getArmyDataList(AllianceWarMapNode mapNode) {
        NodeBattle battle = WorldNodeBattleManager.instance.getBattleWrite(mapNode.getBattleId());
        if (battle == null) {
            LoggerService.debug("getArmyDataList mapNode:{},battleId:{} is null", mapNode.getId(), mapNode.getBattleId());
            return new ArrayList<BattleTroopData>();
        }
        List<BattleTroopData> ret = new ArrayList<BattleTroopData>();
        List<TroopInfo> troopInfos = new ArrayList<TroopInfo>();
        LoggerService.debug("get army list, node {}, defence troop {},battleId:{}", new Object[] { mapNode.getId(), JsonUtils.toString(mapNode.getDefendTroops()), mapNode.getBattleId() });
        Map<Long, TroopInfo> allTroops = AllianceWarService.instance.getTroopMap(mapNode.getAllianceWarId());
        for (Entry<Long, Long> entry : mapNode.getDefendTroops().entrySet()) {
            TroopInfo troopInfo = allTroops.get(entry.getKey());
            if (troopInfo == null) {
                LoggerService.debug("getArmyDataList troop:{} is null ", entry.getKey());
                continue;
            }
            if (!battle.getCurrentJoinedTroopIds().contains(troopInfo.getUserId())) {
                troopInfos.add(troopInfo);
            }
        }

        GameUtility.randomSort(troopInfos);
        LoggerService.debug("get army list, node {}, marching troop {}", new Object[] { mapNode.getId(), JsonUtils.toString(mapNode.getMarchingTroops()) });
        List<TroopInfo> marchingTroops = new ArrayList<TroopInfo>();
        for (long userId : mapNode.getMarchingTroops().keySet()) {
            TroopInfo troopInfo = allTroops.get(userId);
            if (troopInfo == null) {
                LoggerService.debug("getArmyDataList troop:{} is null ", userId);
                continue;
            }
            marchingTroops.add(troopInfo);
        }

        Collections.sort(marchingTroops, new Comparator<TroopInfo>() {
            @Override
            public int compare(TroopInfo o1, TroopInfo o2) {
                return Long.compare(o1.getEndMarchTime(), o2.getEndMarchTime());
            }
        });

        for (TroopInfo troopInfo : marchingTroops) {
            if (!battle.getCurrentJoinedTroopIds().contains(troopInfo.getUserId())) {
                troopInfos.add(troopInfo);
            }
        }

        LoggerService.debug("get army list, node {}, attacking troop {}", new Object[] { mapNode.getId(), JsonUtils.toString(mapNode.getAttackTroops()) });
        for (Long userId : mapNode.getAttackTroops()) {
            if (!battle.getCurrentJoinedTroopIds().contains(userId)) {
                TroopInfo troopInfo = allTroops.get(userId);
                troopInfos.add(troopInfo);
            }
        }

        for (TroopInfo troopInfo : troopInfos) {
            ret.add(AllianceTroopService.instance.buildBattleTroopData(battle, mapNode, troopInfo));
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

    public Map<Long, ViewUserSimple> getBattleUserList(AllianceWarMapNode mapNode, NodeBattle battle) {
        List<BattleTroopData> armies = battle.getCurrentJoinedTroopDataList();
        Map<Long, ViewUserSimple> ret = new HashMap<Long, ViewUserSimple>();
        for (BattleTroopData army : armies) {
            ViewUserSimple view = null;
            view = ViewService.instance.createBattleUserView(army.userId, army.troopId);
            ret.put(army.userId, view);
        }
        return ret;
    }

    public void addMarchTroop(AllianceWarMapNode mapNode, AllianceWarMarch marchingTroop) {
        AllianceWarMapNode toNode = AllianceWarMapNodeManager.instance.getWriteNode(marchingTroop.getTo());
        TroopInfo troopInfo = AllianceTroopService.instance.getTroopInfoByUserId(marchingTroop.getUserId());
        toNode.addMarchTroop(troopInfo.getUserId(), troopInfo.getUserId());

        AllianceTroopService.instance.sendAlliBattleAddTroopMessage(mapNode, troopInfo);
        toNode.update();
    }

    public void arriveNode(AllianceWarMapNode node, TroopInfo troop) {
        troop.setWithdraw(false);
        AllianceTroopService.instance.update(troop);
        removeMarch(node, troop);
        node.removeWaitingAttack(troop.getUserId());
        node.update();

        if (troop.getMarchType() != MarchType.goHome) {
            ViewAlliBattleUpdataData res = ViewService.instance.createRemoveMarchDataByUserId(troop.getUserId());
            AllianceWarReplayService.instance.createMessage(res, troop.getWarId());
        }
    }

    public void removeMarch(AllianceWarMapNode node, TroopInfo troop) {
        AllianceWarMarch march = AllianceWarMarchManager.instance.getWriteTroop(troop.getUserId());
        if (march != null) {
            march.delete();
        }
        node.removeMarching(troop.getUserId());
        node.update();
        
        if (node.isInBattle()) {
            NodeBattle battle = WorldNodeBattleManager.instance.getBattleRead(node.getBattleId());
            WorldNodeBattleManager.instance.setWatchBattleCache(battle.getId(), null);
        }
    }

    final protected void normalEnter(AllianceWarMapNode node, TroopInfo troop) {
        node.addDefendTroop(troop.getUserId(), troop.getUserId());
        AllianceWarReplayService.instance.createMessage(ViewService.instance.createAddTroopUpdateData(node.getConfIndex(), troop), troop.getWarId());
        node.update();
        node.needSync();
        //
        troop.setCurrentHomeNode(node.getId());
        troop.setTroopStatus(TroopStatus.stay);
        troop.setMarchType(MarchType.defence);
        troop.setStartPosition(0);
        AllianceTroopService.instance.update(troop);
    }

    public void finishBattle(AllianceWarMapNode mapNode, BattleResult battleResult) {
        mapNode.setInBattle(false);
        mapNode.update();
        mapNode.needSync();
    }

    public void leaveMapNode(AllianceWarMapNode fromNode, long userId) {
        if (fromNode.getDefendTroops().containsKey(userId)) {
            fromNode.removeDefencer(userId);
            fromNode.update();

            ViewAlliBattleUpdataData res = ViewService.instance.createRemoveTroopMessage((int) fromNode.getConfIndex(), userId);
            AllianceWarReplayService.instance.createMessage(res, fromNode.getAllianceWarId());
        }

    }

    public void failedBattle(AllianceWarMapNode mapNode) {
        mapNode.clearAttackingTroops();
        mapNode.update();
        mapNode.needSync();
    }

    public boolean isTroopInBattle(AllianceWarMapNode node, TroopInfo troop) {
        if (node.isInBattle()) {
            if (troop.getStatus() == TroopStatus.battle) {
                LoggerService.debug("removeMarch-error troopId:{} is in battle mapNode:{},battleId:{}", troop.getUserId(), node.getNodeId(), node.getBattleId());
                throw RPCExceptions.unknow();
            }

            NodeBattle battle = WorldNodeBattleManager.instance.getBattleWrite(node.getBattleId());
            if (battle.willJoin(troop.getUserId())) {
                return true;
            }
        }
        return false;
    }

    public void withdraw(AllianceWarMapNode node, TroopInfo troop) {
        if (node.getId() == troop.getToNodeId()) {
            LoggerService.debug("withdraw  troopId:{} ,nodeId:{}", troop.getUserId(), node.getId());
            // 从node撤退
            removeMarch(node, troop);
            node.removeAttacker(troop.getUserId());
            node.removeWaitingAttack(troop.getUserId());
            AllianceTroopService.instance.sendBattleEngineDeleteMarchingData(node, troop);

            if (isTroopInBattle(node, troop)) {
                NodeBattle battle = WorldNodeBattleManager.instance.getBattleWrite(node.getBattleId());
                LoggerService.debug("removeMarch troopId:{} is in battle mapNode:{},battleId:{}", troop.getUserId(), node.getNodeId(), node.getBattleId());
                AllianceWarBattleService.instance.fight(battle);
            }

        }
    }

    static final public void removeUserFromNode(AllianceWarMapNode node, long userId) {
        node.removeAttacker(userId);
        boolean rmv = node.removeDefencer(userId);
        if (rmv) {
            ViewAlliBattleUpdataData res = ViewService.instance.createRemoveTroopMessage(node.getConfIndex(), userId);
            AllianceWarReplayService.instance.createMessage(res, node.getAllianceWarId());
        }
        AllianceWarMarch march = AllianceWarMarchManager.instance.getWriteTroop(userId);
        if (march != null) {
            march.delete();
        }

        node.removeMarching(userId);
        node.removeAttacker(userId);
        node.update();
        node.needSync();
    }

}
