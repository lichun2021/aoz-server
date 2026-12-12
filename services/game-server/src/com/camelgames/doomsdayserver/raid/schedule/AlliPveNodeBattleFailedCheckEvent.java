package com.camelgames.doomsdayserver.raid.schedule;

import com.camelgames.doomsdayserver.raid.battlelogic.AlliPveBattleService;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;

public class AlliPveNodeBattleFailedCheckEvent extends ScheduleEvent {

    private long battleId;
    private long nodeId;

    public AlliPveNodeBattleFailedCheckEvent(long delay, long battleId, long nodeId) {
        super(delay);
        this.battleId = battleId;
        this.nodeId = nodeId;
    }

    @Override
    public void exec() {
        LoggerService.debug("allibattle fight final check battleId:{},nodeId:{}", battleId, nodeId);
        AlliPveBattleService.instance.checkFailedBattle(battleId, nodeId);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + battleId;
    }

}
