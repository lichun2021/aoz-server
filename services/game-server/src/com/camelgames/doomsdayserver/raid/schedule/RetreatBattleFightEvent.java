package com.camelgames.doomsdayserver.raid.schedule;

import com.camelgames.doomsdayserver.battlefield.world.BattlefieldNodeBattle;
import com.camelgames.doomsdayserver.raid.battlelogic.AlliPveBattleLogic;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.Time;

public class RetreatBattleFightEvent extends ScheduleEvent {

    long battleId;

    public RetreatBattleFightEvent(long battleId, long time) {
        super(time - Time.nowLong());
        this.battleId = battleId;
    }

    @Override
    public void exec() {
        LoggerService.debug("RetreatBattleFightEvent battleId:{}", battleId);
        BattlefieldNodeBattle battle = AlliPveBattleLogic.instance.getBattleRead(battleId);
        if (battle != null) {
            AlliPveBattleLogic.instance.lockNodes(battle.getNodeId());
            battle = AlliPveBattleLogic.instance.getBattleWrite(battleId);
        }
        if (battle != null) {
            AlliPveBattleLogic.instance.fight(battle);
        }
    }

}
