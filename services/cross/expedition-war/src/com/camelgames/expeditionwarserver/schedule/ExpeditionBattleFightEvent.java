package com.camelgames.expeditionwarserver.schedule;

import com.camelgames.expeditionwarserver.service.LoggerService;
import com.camelgames.expeditionwarserver.service.battle.ExpeditionBattleService;
import com.camelgames.expeditionwarserver.world.ExpeditionBattle;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNode;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNodeManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionBattleManager;
import com.camelgames.tools.Time;

public class ExpeditionBattleFightEvent extends ExpeditionScheduleEvent {
    long battleId;

    public ExpeditionBattleFightEvent(long battleId, long time) {
        super(time - Time.nowLong());
        this.battleId = battleId;
    }

    @Override
    public String getId() {
        return ExpeditionBattleFightEvent.class.getSimpleName() + battleId;
    }

    @Override
    public void exec() {
        ExpeditionMapNodeManager.getInstance(ExpeditionMapNode.getWarIdByBattleId(battleId)).lockNode(ExpeditionMapNode.getMapNodeByBattleId(battleId));
        ExpeditionBattle battle = WorldExpeditionBattleManager.getInstance(ExpeditionMapNode.getWarIdByBattleId(battleId)).getBattleRead(battleId);
        LoggerService.debug("BattleFightEvent battleId:{}", battleId);
        if (battle != null) {
            ExpeditionBattleService.instance.fight(battle, null);
        }
    }
}
