package com.camelgames.legendwarserver.schedule;

import com.camelgames.legendwarserver.service.LoggerService;
import com.camelgames.legendwarserver.service.battle.LegendBattleService;
import com.camelgames.legendwarserver.world.LegendBattle;
import com.camelgames.legendwarserver.world.LegendMapNode;
import com.camelgames.legendwarserver.world.LegendMapNodeManager;
import com.camelgames.legendwarserver.world.WorldLegendBattleManager;
import com.camelgames.tools.Time;

public class LegendBattleFightEvent extends LegendScheduleEvent {
    long battleId;

    public LegendBattleFightEvent(long battleId, long time) {
        super(time - Time.nowLong());
        this.battleId = battleId;
    }

    @Override
    public String getId() {
        return LegendBattleFightEvent.class.getSimpleName() + battleId;
    }

    @Override
    public void exec() {
        LegendMapNodeManager.getInstance(LegendMapNode.getWarIdByBattleId(battleId)).lockNode(LegendMapNode.getMapNodeByBattleId(battleId));
        LegendBattle battle = WorldLegendBattleManager.getInstance(LegendMapNode.getWarIdByBattleId(battleId)).getBattleRead(battleId);
        LoggerService.debug("BattleFightEvent battleId:{}", battleId);
        if (battle != null) {
            LegendBattleService.instance.fight(battle,null);
        }
    }
}
