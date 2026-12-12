package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.OfflineMsgService;

public class FinishWorldStageOfflineMsgEvent extends ScheduleEvent {
    private List<Long> userIds;
    private int startPos;
    private final static int STEP_USER_COUNT = 100;
    private int stageLevel;

    public FinishWorldStageOfflineMsgEvent(int startPos, List<Long> userIds, int stageLevel) {
        super(0);
        this.startPos = startPos;
        this.userIds = userIds;
        this.stageLevel = stageLevel;
    }

    @Override
    public String getId() {
        return null;
    }

    @Override
    public void exec() {
        LoggerService.info("start send world stage offline msg! startpos={}, totalcount={}", startPos, userIds.size());
        int newPos = startPos + STEP_USER_COUNT;
        for (int i = startPos; i < Math.min(userIds.size(), newPos); ++i) {
            long userId = userIds.get(i);
            OfflineMsgService.instance.recordMessage(userId, NoticeType.OpenWorld, stageLevel);
        }
        if (newPos < userIds.size()) {
            ScheduleEventManager.instance.submit(new FinishWorldStageOfflineMsgEvent(newPos, userIds, stageLevel));
        }
    }
}
