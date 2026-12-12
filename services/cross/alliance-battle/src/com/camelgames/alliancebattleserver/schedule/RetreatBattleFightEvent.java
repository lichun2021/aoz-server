package com.camelgames.alliancebattleserver.schedule;

import com.camelgames.alliancebattleserver.service.AllianceWarBattleService;
import com.camelgames.alliancebattleserver.world.AllianceWarMapNode;
import com.camelgames.alliancebattleserver.world.AllianceWarMapNodeManager;
import com.camelgames.alliancebattleserver.world.NodeBattle;
import com.camelgames.alliancebattleserver.world.WorldNodeBattleManager;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.Time;

public class RetreatBattleFightEvent extends ScheduleEvent {
    long battleId;
    long nodeId;

    public RetreatBattleFightEvent(long battleId, long nodeId, long time) {
        super(time - Time.nowLong());
        this.battleId = battleId;
        this.nodeId = nodeId;
    }

    @Override
    public void exec() {
        LoggerService.debug("RetreatBattleFightEvent battleId:{}", battleId);
        AllianceWarMapNode mapNode = AllianceWarMapNodeManager.instance.getWriteNode(nodeId);
        if (mapNode != null) {
            if (mapNode.isInBattle()) {
                NodeBattle battle = WorldNodeBattleManager.instance.getBattleWrite(battleId);
                if (battle != null) {
                    AllianceWarBattleService.instance.fight(battle);
                } else {
                    LoggerService.debug("RetreatBattleFightEvent battleId:{},nodeId:{} not inbattle", battleId, mapNode.getId());
                }
            }
        }else {
            LoggerService.debug("RetreatBattleFightEvent-error battleId:{},nodeId:{}", battleId,nodeId);
        }
    }

}
