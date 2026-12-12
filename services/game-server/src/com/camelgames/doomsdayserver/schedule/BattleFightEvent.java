package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.world.Battle;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldBattleManager;
import com.camelgames.tools.Time;

public class BattleFightEvent extends ScheduleEvent {
    long battleId;

    public BattleFightEvent(long battleId, long time) {
        super(time - Time.nowLong());
        this.battleId = battleId;
    }

    @Override
    public String getId() {
        return BattleFightEvent.class.getSimpleName() + battleId;
    }

    @Override
    public void exec() {
        MapNodeManager.getInstance().lockNode(MapNode.getMapNodeByBattleId(battleId));
        Battle battle = WorldBattleManager.getInstance().getBattleRead(battleId);
        LoggerService.debug("BattleFightEvent battleId:{}", battleId);
        if (battle != null) {
            BattleService.instance.fight(battle,null);
        }
    }
}
