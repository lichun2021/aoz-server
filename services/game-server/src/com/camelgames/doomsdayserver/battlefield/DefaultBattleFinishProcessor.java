package com.camelgames.doomsdayserver.battlefield;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.battlefield.bean.BattleUnit;
import com.camelgames.doomsdayserver.battlefield.world.BattleFieldMapNode;
import com.camelgames.doomsdayserver.battlefield.world.BattlefieldNodeBattle;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;

public abstract class DefaultBattleFinishProcessor {
    protected DefaultBattleLogic battleLogic;

    abstract protected void sendReportResultMessage(Map<Integer, List<Long>> serverReportResultIds, long allianceWarId);

    abstract protected void processEndBattleMessage(BattlefieldNodeBattle battle, boolean isAttackerWin, BattleFieldMapNode mapNode, List<BattleUnit> winTroops, List<BattleUnit> loseTroops,
            List<Long> allUsers);

    abstract protected void sendQuickFightMsg(BattleFieldBattleResult battleResult, BattleFieldMapNode mapNode, BattlefieldNodeBattle battle);

    abstract protected void finishWar(BattleFieldMapNode mapNode, long winner, BattleFieldBattleResult battleResult);

    abstract protected BattleFieldBattleResult processBattleResult(BattlefieldNodeBattle battle);

    abstract protected boolean checkBattleValid(BattleFieldMapNode mapNode, BattlefieldNodeBattle battle);

    final public void checkFailedBattle(long battleId, long nodeId) {
        battleLogic.lockNodes(nodeId);
        // 如果战斗没有在failedBattle中处理
        BattleFieldMapNode node = battleLogic.getReadNode(nodeId);
        if (node == null) {
            // 战场已经结束
            LoggerService.debug("failedBattle error battleId:{},nodeId:{} is null ", battleId, nodeId);
            return;
        }

        long now = Time.nowLong();
        if (node.isInBattle()) {
            BattlefieldNodeBattle battle = battleLogic.getBattleWrite(battleId);
            if (battle == null || (now - battle.getFinishTime()) >= 25 * Time.Second) {
                forceFailedBattle(nodeId, battleId);
            }
        }
    }

    // 出现异常的最后一次机会,简单粗暴,全部回家
    private void forceFailedBattle(long nodeId, long battleId) {
        BattleFieldMapNode mapNode = battleLogic.getWriteNode(nodeId);
        BattlefieldNodeBattle battle = battleLogic.getBattleWrite(battleId);
        if (mapNode == null) {
            LoggerService.debug("forceFailedBattle check battle is battleId:{},nodeId:{} is null", battleId, nodeId);
            return;
        }

        mapNode.setInBattle(false);
        mapNode.update();

        if (battle != null) {
            battleLogic.submitDeleteBattle(battle);
        } else {
            LoggerService.debug("failedBattle check battle is null battleId:{},nodeId:{}", battleId, nodeId);
            return;
        }

        List<Long> allFightingUser = new ArrayList<Long>();
        allFightingUser.addAll(mapNode.getDefendTroops().values());
        allFightingUser.addAll(mapNode.getAttackUsers());
        allFightingUser.addAll(mapNode.getWaitingAttackMap().values());

        List<Long> troopsInNode = mapNode.getTroopsInNode();

        mapNode.clearAttackingTroops();
        mapNode.clearDefenceTroops();
        mapNode.clearWaitingAttackTroops();
        mapNode.update();
        battleLogic.deleteBattleWatcher(battle.getId());

        List<Long> lockNodeList = new ArrayList<Long>();
        long warId = mapNode.getAllianceWarId();
        List<BattleUnit> allLoses = new ArrayList<BattleUnit>();
        for (long troopId : troopsInNode) {
            BattleUnit troop = battleLogic.getBattleUnit(troopId);
            long homeNodeId = battleLogic.getHeadQuarterNode(troop.getUserId(), warId);
            lockNodeList.add(homeNodeId);
            lockNodeList.add(troop.getToNodeId());
            allLoses.add(troop);
        }
        battleLogic.lockNodes(lockNodeList.toArray(new Long[0]));
        LoggerService.debug("forceFailedBattle node:{},battleId:{},attackingTroops:{},marchings:{},defencers:{},waitingAttack:{}", nodeId, battleId, JsonUtils.toString(mapNode.getAttackTroops()),
                JsonUtils.toString(mapNode.getMarchingTroops()), JsonUtils.toString(mapNode.getDefendTroops()), JsonUtils.toString(mapNode.getWaitingAttackMap()));

        for (long troopId : troopsInNode) {
            BattleUnit troop = battleLogic.getBattleUnit(troopId);
            if (troop == null) {
                LoggerService.debug("forceFailedBattle troopId:{}", troopId);
                continue;
            }
            battleLogic.goHomeOnFailed(troop.getUserId(), troop.getBattleUnitId());
        }

        processEndBattleMessage(battle, false, mapNode, new ArrayList<BattleUnit>(), allLoses, allFightingUser);

    }

    // 节点战斗出现异常
    final public void failedBattle(long nodeId, long battleId) {
        // 找到进攻者,将进攻者的队伍飞回主城
        battleLogic.lockNodes(nodeId);
        BattleFieldMapNode mapNode = battleLogic.getWriteNode(nodeId);
        if (mapNode == null) {
            // 战场已经结束
            LoggerService.debug("failedBattle error battleId:{},nodeId:{} is null ", battleId, nodeId);
            return;
        }

        mapNode.setInBattle(false);
        mapNode.update();

        BattlefieldNodeBattle battle = battleLogic.getBattleWrite(mapNode.getBattleId());
        if (battle != null) {
            battleLogic.submitDeleteBattle(battle);
        } else {
            LoggerService.debug("failedBattle check battle is null battleId:{},nodeId:{}", battleId, nodeId);
            return;
        }

        List<Long> lockList = new ArrayList<Long>();

        // 找到节点的所有的军队,defence驻防,其余的都回家
        List<Long> lockTroops = new ArrayList<Long>();
        lockTroops.addAll(mapNode.getDefendTroops().keySet());
        lockTroops.addAll(mapNode.getAttackTroops());
        lockTroops.addAll(mapNode.getMarchingTroops().keySet());
        lockTroops.addAll(mapNode.getWaitingAttackMap().keySet());

        List<Long> lockNodes = new ArrayList<Long>();
        for (Long troopId : lockTroops) {
            BattleUnit troopInfo = battleLogic.getBattleUnit(troopId);
            lockList.add(troopInfo.getFromNodeId());
            lockList.add(troopInfo.getToNodeId());
        }
        battleLogic.lockNodes(lockNodes.toArray(new Long[0]));

        LoggerService.debug("failedBattle node:{},battleId:{},attackingTroops:{},marchings:{},defencers:{},waitingAttacks{}", nodeId, battleId, JsonUtils.toString(mapNode.getAttackTroops()),
                JsonUtils.toString(mapNode.getMarchingTroops()), JsonUtils.toString(mapNode.getDefendTroops()), JsonUtils.toString(mapNode.getWaitingAttackMap()));
        Map<Long, Long> troops = new HashMap<Long, Long>(mapNode.getMarchingTroops());
        for (long troopId : troops.keySet()) {
            BattleUnit troopInfo = battleLogic.getBattleUnit(troopId);
            battleLogic.goHome(troopInfo.getUserId(), troopInfo.getBattleUnitId());
        }

        List<Long> attackingTroops = new ArrayList<Long>(mapNode.getAttackTroops());
        List<BattleUnit> loses = new ArrayList<BattleUnit>();
        for (long trId : attackingTroops) {
            BattleUnit troopInfo = battleLogic.getBattleUnit(trId);
            battleLogic.goHome(troopInfo.getUserId(), troopInfo.getBattleUnitId());
            loses.add(troopInfo);
        }

        for (long trId : mapNode.getWaitingAttackMap().keySet()) {
            BattleUnit troopInfo = battleLogic.getBattleUnit(trId);
            battleLogic.goHome(troopInfo.getUserId(), troopInfo.getBattleUnitId());
            loses.add(troopInfo);
        }

        troops = new HashMap<Long, Long>(mapNode.getDefendTroops());
        List<BattleUnit> wins = new ArrayList<BattleUnit>();
        for (long troopId : troops.keySet()) {
            BattleUnit troopInfo = battleLogic.getBattleUnit(troopId);
            try {
                battleLogic.enterNode(troopInfo, mapNode);
                wins.add(troopInfo);
            } catch (Exception e2) {
                battleLogic.goHome(troopInfo.getUserId(), troopInfo.getBattleUnitId());
                LoggerService.error("enter node failed after battle finished failed, troop id " + troopInfo.getUserId() + ", user " + troopInfo.getUserId(), e2);
            }
        }

        mapNode.clearAttackingTroops();
        mapNode.clearWaitingAttackTroops();
        mapNode.update();

        List<Long> allFightingUser = new ArrayList<Long>();
        allFightingUser.addAll(mapNode.getDefendTroops().values());
        allFightingUser.addAll(mapNode.getAttackUsers());
        allFightingUser.addAll(mapNode.getWaitingAttackMap().values());
        processEndBattleMessage(battle, false, mapNode, wins, loses, allFightingUser);
    }

    final public void finishBattle(BattlefieldNodeBattle battle) {
        // 如果当前allianceWar已经超过时间那么不做结算
        BattleFieldMapNode mapNode = battleLogic.getWriteNode(battle.getNodeId());
        long finishStartTime = Time.nowLong();
        if (mapNode == null) {
            LoggerService.debug("war is finish can not finish battle battleId:{},nodeId:{}", battle.getId(), battle.getNodeId());
            return;
        }

        boolean canProcessFinishBattle = checkBattleValid(mapNode, battle);
        if (!canProcessFinishBattle) {
            LoggerService.debug("finishBattle battle-war is invalid battleId:{}", battle.getId());
            return;
        }

        BattleFieldBattleResult battleResult = processBattleResult(battle);

        // 防守方先处理，确定中立节点所属关系
        List<BattleUnit> troops = new ArrayList<BattleUnit>();
        List<Long> lockUsers = new ArrayList<Long>();
        for (BattleUnit troopInfo : battleResult.troops) {
            if (battleResult.defenders.contains(troopInfo.getUserId())) {
                troops.add(troopInfo);
                if (troopInfo.getUserId() != UserInfo.NPC_USER) {
                    lockUsers.add(troopInfo.getUserId());
                }
            }
        }
        for (BattleUnit troopInfo : battleResult.troops) {
            if (battleResult.attackers.contains(troopInfo.getUserId())) {
                troops.add(troopInfo);
                if (troopInfo.getUserId() != UserInfo.NPC_USER) {
                    lockUsers.add(troopInfo.getUserId());
                }
            }
        }

        mapNode.setInBattle(false);
        mapNode.update();
        mapNode.needSync();
        battleLogic.submitDeleteBattle(battle);

        boolean isFinish = false;
        if (mapNode.getBattleFieldNodeType() == BattleFieldMapNode.BattleFieldNodeType.AlliWarHeadquarters) {
            isFinish = battleResult.isAttackerWin;
            if (isFinish) {
                long winner = battleResult.attackers.iterator().next();
                finishWar(mapNode, winner, battleResult);
            }
        }

        List<BattleUnit> winTroops = new ArrayList<BattleUnit>();
        List<BattleUnit> loseTroops = new ArrayList<BattleUnit>();
        if (!isFinish) {
            List<Long> allUsers = new ArrayList<Long>();
            for (BattleUnit troopInfo : troops) {
                allUsers.add(troopInfo.getUserId());
                troopInfo.setRetreat(false);
                battleLogic.updateTroopUnit(troopInfo);
                if (battleResult.retreatUserIds.contains(troopInfo.getUserId())) {
                    battleLogic.withdraw(troopInfo);
                } else {
                    boolean isDefencer = battleResult.defenders.contains(troopInfo.getUserId());
                    boolean isLoser = (battleResult.isAttackerWin && isDefencer) || (!battleResult.isAttackerWin && !isDefencer);
                    if (isLoser || troopInfo.getSoldiers().isEmpty()) {
                        battleLogic.loseTroop(troopInfo, mapNode);
                        if (isLoser) {
                            loseTroops.add(troopInfo);
                        }
                    } else {
                        battleLogic.enterNode(troopInfo, mapNode);
                        winTroops.add(troopInfo);
                    }
                }
            }

            if (battle.isQuickFight()) {
                sendQuickFightMsg(battleResult, mapNode, battle);

            }

            processEndBattleMessage(battle, battleResult.isAttackerWin, mapNode, winTroops, loseTroops, allUsers);
            // 通知gameServer发邮件
            sendReportResultMessage(battleResult.serverReportResultIds, mapNode.getAllianceWarId());
        }
        // 清空attackingTroops
        mapNode.clearAttackingTroops();
        mapNode.update();

        LoggerService.debug("finish alliBattle battleId:{},useTime:{}", battle.getId(), (Time.nowLong() - finishStartTime));

        if (!isFinish) {
            // 如果有等待军队,则执行下一场战斗
            battleLogic.startWaitingAttack(mapNode);
        }
    }

}
