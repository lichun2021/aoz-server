package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.OfflineMsgService;

public class FinishSuperCarnivalWarOfflineMsgEvent extends ScheduleEvent {
    private List<Long> userIds;
    private int startPos;
    private final static int STEP_USER_COUNT = 100;

    public FinishSuperCarnivalWarOfflineMsgEvent(int startPos, List<Long> userIds) {
        super(0);
        this.startPos = startPos;
        this.userIds = userIds;
    }

    @Override
    public String getId() {
        return null;
    }

    @Override
    public void exec() {
        LoggerService.info("start send supercarnival offline msg! startpos={}, totalcount={}", startPos, userIds.size());
        int newPos = startPos + STEP_USER_COUNT;
        for (int i = startPos; i < Math.min(userIds.size(), newPos); ++i) {
            long userId = userIds.get(i);
            OfflineMsgService.instance.recordMessage(userId, NoticeType.SuperCarnivalWarStart, null);
        }
        if (newPos < userIds.size()) {
            ScheduleEventManager.instance.submit(new FinishSuperCarnivalWarOfflineMsgEvent(newPos, userIds));
        }
    }
}
