package com.camelgames.alliancebattleserver.schedule;

import com.camelgames.alliancebattleserver.service.AllianceTroopService;
import com.camelgames.alliancebattleserver.service.LoggerService;
import com.camelgames.alliancebattleserver.world.AllianceWarMapNodeManager;
import com.camelgames.alliancebattleserver.world.AllianceWarMarch;
import com.camelgames.alliancebattleserver.world.AllianceWarMarchManager;

public class AlliBattleFinishMarchingEvent extends ScheduleEvent {
    long userId;
    private long nodeId;
    private long fromNode;

    public AlliBattleFinishMarchingEvent(long userId, long nodeId, long fromNode, long delay) {
        super(delay);
        this.userId = userId;
        this.nodeId = nodeId;
        this.fromNode = fromNode;

    }

    @Override
    public void exec() {
        AllianceWarMapNodeManager.instance.lockNodes(nodeId, fromNode);
        AllianceWarMarch march = AllianceWarMarchManager.instance.getWriteTroop(userId);
        // 这里有个并发可能,要检查null
        if (march == null) {
            LoggerService.error("AlliBattleFinishMarchingEvent nodeId:{},userId:{},march is null", nodeId, userId);
            return;
        }

        LoggerService.debug("finisMarchEvent marchType:{},troopId:{},from:{},to:{},endMarchTime:{}", march.getMarchType(), march.getId(), march.getFrom(), march.getTo(), march.getEndMarchTime());
        // 这里有个并发可能
        if (nodeId == march.getTo()) {
            AllianceTroopService.instance.finishMarchEvent(userId);
        }
    }

    @Override
    public String getId() {
        return AlliBattleFinishMarchingEvent.class.getSimpleName() + userId;
    }

    @Override
    public void onFailed(Throwable e) {
        AllianceTroopService.instance.goHome(userId);

    }

}
