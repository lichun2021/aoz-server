package com.camelgames.alliancebattleserver.service.nodeoperator;

import com.camelgames.alliancebattleserver.bean.TroopInfo;
import com.camelgames.alliancebattleserver.service.AllianceWarService;
import com.camelgames.alliancebattleserver.service.LoggerService;
import com.camelgames.alliancebattleserver.service.battle.BattleResult;
import com.camelgames.alliancebattleserver.world.AllianceWarMapNode;

public class HeadQuarterOperator extends NodeOperator {
    public static HeadQuarterOperator instance = new HeadQuarterOperator();

    @Override
    public void enterNode(AllianceWarMapNode node, TroopInfo troop) {
        if (!NodeOperator.isEnemy(node, troop.getUserId())) {
            normalEnter(node, troop);
        } else {
            // 敌方进入,战斗结束,进入结算
            LoggerService.debug("HeadQuarterOperator-enter nodeId:{},troopUser:{}", node.getId(), troop.getUserId());
            // AllianceWarService.instance.winWarComplete(node, true,troop.getUserId());
            AllianceWarService.instance.submitCompleteWarEvent(node.getAllianceWarId(), troop.getUserId(), node.getId());
        }
    }

    @Override
    public void finishBattle(AllianceWarMapNode mapNode, BattleResult battleResult) {
        super.finishBattle(mapNode, battleResult);
        // 进入结算操作,此时要锁定allianceWar
        if (battleResult.isAttackerWin) {
            AllianceWarService.instance.submitCompleteWarEvent(mapNode.getAllianceWarId(), battleResult.attackers.iterator().next(), mapNode.getId());
        }
    }
}
