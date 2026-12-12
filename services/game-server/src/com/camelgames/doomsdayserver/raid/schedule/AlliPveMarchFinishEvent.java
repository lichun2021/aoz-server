package com.camelgames.doomsdayserver.raid.schedule;

import com.camelgames.doomsdayserver.battlefield.world.BattleFieldMarch;
import com.camelgames.doomsdayserver.raid.battlelogic.AlliPveBattleLogic;
import com.camelgames.doomsdayserver.raid.battlelogic.AlliPveMarchingService;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;

public class AlliPveMarchFinishEvent extends ScheduleEvent {

    long userId;
    private long nodeId;
    private long troopId;

    public AlliPveMarchFinishEvent(long userId, long nodeId, long delay, long troopId) {
        super(delay);
        this.userId = userId;
        this.nodeId = nodeId;
        this.troopId = troopId;
    }

    @Override
    public void exec() {
        AlliPveBattleLogic.instance.lockNodes(nodeId);
        BattleFieldMarch march = AlliPveBattleLogic.instance.getWriteTroop(troopId);
        // 这里有个并发可能,要检查null
        if (march == null) {
            return;
        } else if (march.isDeleted()) {
            LoggerService.debug("march troopId:{} is deleted ", troopId);
            return;
        }

        LoggerService.debug("finisMarchEvent marchType:{},warId:{},userId:{},troopId:{},from:{},to:{},endMarchTime:{},targetNodeId:{}", march.getMarchType(),
                march.getWarId(), userId, march.getId(), march.getFrom(), march.getTo(), march.getEndMarchTime(), nodeId);
        // 这里有个并发可能
        if (nodeId == march.getTo()) {
            AlliPveMarchingService.instance.finishMarchEvent(userId, troopId);
        }
    }

    @Override
    public String getId() {
        return AlliPveMarchFinishEvent.class.getSimpleName() + troopId;
    }

    @Override
    public void onFailed(Throwable e) {
        AlliPveMarchingService.instance.goHomeOnFailed(userId, troopId);

    }

}
