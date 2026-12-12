package com.camelgames.doomsdayserver.schedule;

import java.util.Map;

import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;


public class UserSyncTimeUpdateMapEvent extends ScheduleEvent {
    public final static int UPDATE_LIMIT_COUNT = 100; //一次更新的用户数
    private Map<Long, Integer> map;

    public UserSyncTimeUpdateMapEvent(Map<Long, Integer> m) {
        super(0);
        this.map = m;
    }

    @Override
    public void exec() {
        try {
            LoggerService.debug("user sync time update event running, need update {} user data!", map.size());
            AccountService.instance.updateDBLastSyncTime(map, UPDATE_LIMIT_COUNT);
            if (map.size() > 0) {
                ScheduleEventManager.instance.submit(new UserSyncTimeUpdateMapEvent(map));
            }
        } catch (Exception e) {
            LoggerService.error("", e);
        }
    }
}
