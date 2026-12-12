package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.OfflineMsgService;

public class FinishWorldMissionOfflineMsgEvent extends ScheduleEvent {
    private List<Long> userIds;
    private int startPos;
    private final static int STEP_USER_COUNT = 100;
    private int gid;
    private int index;

    public FinishWorldMissionOfflineMsgEvent(int startPos, List<Long> userIds, int gid, int index) {
        super(0);
        this.startPos = startPos;
        this.userIds = userIds;
        this.gid = gid;
        this.index = index;
        LoggerService.info("create world mission offline msg! totalcount={} gid={} index={}", userIds.size(), gid, index);
    }

    @Override
    public String getId() {
        return null;
    }

    @Override
    public void exec() {
        LoggerService.info("start send world mission offline msg! startpos={}, totalcount={} gid={} index={}", startPos, userIds.size(), gid, index);
        int newPos = startPos + STEP_USER_COUNT;
        for (int i = startPos; i < Math.min(userIds.size(), newPos); ++i) {
            long userId = userIds.get(i);
            OfflineMsgService.instance.recordMessage(userId, NoticeType.OpenWorldMission, null);
        }
        if (newPos < userIds.size()) {
            ScheduleEventManager.instance.submit(new FinishWorldMissionOfflineMsgEvent(newPos, userIds, gid, index));
        }
    }
}
