package com.camelgames.doomsdayserver.schedule;

import java.util.Map;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.UserOnlineTimeManager;


public class UserOnlineTimeUpdateEvent extends ScheduleEvent {
    public UserOnlineTimeUpdateEvent() {
        super(0);
    }

    @Override
    public void exec() {
        if (Bootstrap.isStarted()) {
            try {
                final Map<Long, Integer> map = UserOnlineTimeManager.instance.getAndClearUserOnlineMap();
                if (map.size() > 0) {
                    new UserOnlineTimeUpdateMapEvent(map).exec();
                }
            } catch (Exception e) {
                LoggerService.error("", e);
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
