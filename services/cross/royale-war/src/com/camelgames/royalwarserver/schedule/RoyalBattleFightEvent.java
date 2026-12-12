package com.camelgames.royalwarserver.schedule;

import com.camelgames.royalwarserver.service.LoggerService;
import com.camelgames.royalwarserver.service.battle.RoyalBattleService;
import com.camelgames.royalwarserver.world.RoyalBattle;
import com.camelgames.royalwarserver.world.RoyalMapNode;
import com.camelgames.royalwarserver.world.RoyalMapNodeManager;
import com.camelgames.royalwarserver.world.WorldRoyalBattleManager;
import com.camelgames.tools.Time;

public class RoyalBattleFightEvent extends RoyalScheduleEvent {
    long battleId;

    public RoyalBattleFightEvent(long battleId, long time) {
        super(time - Time.nowLong());
        this.battleId = battleId;
    }

    @Override
    public String getId() {
        return RoyalBattleFightEvent.class.getSimpleName() + battleId;
    }

    @Override
    public void exec() {
        RoyalBattle battle = WorldRoyalBattleManager.getInstance(RoyalMapNode.getWarIdByBattleId(battleId),RoyalMapNode.getBattleFieldByBattleId(battleId)).getBattleRead(battleId,RoyalMapNode.getBattleFieldByBattleId(battleId));
        LoggerService.debug("BattleFightEvent battleId:{}", battleId);
        if (battle != null) {
        	RoyalMapNodeManager.getInstance(RoyalMapNode.getWarIdByBattleId(battleId),battle.getBattleField()).lockNode(RoyalMapNode.getMapNodeByBattleId(battleId));
            RoyalBattleService.instance.fight(battle, null);
        }
    }
}
