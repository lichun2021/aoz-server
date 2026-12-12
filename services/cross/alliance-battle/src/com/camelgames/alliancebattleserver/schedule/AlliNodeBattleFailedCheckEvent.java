package com.camelgames.alliancebattleserver.schedule;

import com.camelgames.alliancebattleserver.service.AllianceWarBattleService;
import com.camelgames.alliancebattleserver.service.LoggerService;

//防止出现无法完成的battle,增加一个检查failed操作
public class AlliNodeBattleFailedCheckEvent extends ScheduleEvent {
    private long battleId;
    private long nodeId;
    private int finishCounter;

    public AlliNodeBattleFailedCheckEvent(long delay, long battleId, long nodeId, int finishCounter) {
        super(delay);
        this.battleId = battleId;
        this.nodeId = nodeId;
        this.finishCounter = finishCounter;
    }

    @Override
    public void exec() {
        LoggerService.debug("AlliNodeBattleFailedCheckEvent  final check battleId:{},nodeId:{}", battleId, nodeId);
        AllianceWarBattleService.instance.checkFailedBattle(battleId, nodeId, finishCounter);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + battleId;
    }

}
