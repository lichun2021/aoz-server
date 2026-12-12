package com.camelgames.doomsdayserver.schedule;

import java.util.Map;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;


public class UserSyncTimeUpdateEvent extends ScheduleEvent {
    public UserSyncTimeUpdateEvent() {
        super(0);
    }

    @Override
    public void exec() {
        if (Bootstrap.isStarted()) {
            try {
                final Map<Long, Integer> map = AccountService.instance.getAndClearSyncTimeMap();
                if (map.size() > 0) {
                    new UserSyncTimeUpdateMapEvent(map).exec();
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
