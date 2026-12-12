package com.camelgames.survialwarserver.schedule;

import com.camelgames.survialwarserver.service.LoggerService;
import com.camelgames.survialwarserver.service.battle.SurvivalBattleService;
import com.camelgames.survialwarserver.world.SurvivalBattle;
import com.camelgames.survialwarserver.world.SurvivalMapNode;
import com.camelgames.survialwarserver.world.SurvivalMapNodeManager;
import com.camelgames.survialwarserver.world.WorldSurvivalBattleManager;
import com.camelgames.tools.Time;

public class SurvivalBattleFightEvent extends SurvivalScheduleEvent {
    long battleId;

    public SurvivalBattleFightEvent(long battleId, long time) {
        super(time - Time.nowLong());
        this.battleId = battleId;
    }

    @Override
    public String getId() {
        return SurvivalBattleFightEvent.class.getSimpleName() + battleId;
    }

    @Override
    public void exec() {
        SurvivalMapNodeManager.getInstance(SurvivalMapNode.getWarIdByBattleId(battleId)).lockNode(SurvivalMapNode.getMapNodeByBattleId(battleId));
        SurvivalBattle battle = WorldSurvivalBattleManager.getInstance(SurvivalMapNode.getWarIdByBattleId(battleId)).getBattleRead(battleId);
        LoggerService.debug("BattleFightEvent battleId:{}", battleId);
        if (battle != null) {
            SurvivalBattleService.instance.fight(battle,null);
        }
    }
}
