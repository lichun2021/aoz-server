package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.service.OfflineMsgService;

public class PushOfflineMsgEvent extends ScheduleEvent {

    private long userId;
    private NoticeType type;

    public PushOfflineMsgEvent(long userId, NoticeType type, long delay) {
        super(delay);
        this.userId = userId;
        this.type = type;
    }

    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            return;
        }
        OfflineMsgService.instance.recordMessage(userId, type, null);
    }

    @Override
    public String getId() {
        return PushOfflineMsgEvent.class.getSimpleName() + "_" + userId + "_" + type.id();
    }

}
