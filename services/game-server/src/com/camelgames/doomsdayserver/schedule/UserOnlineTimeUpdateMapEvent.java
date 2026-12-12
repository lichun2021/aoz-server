package com.camelgames.doomsdayserver.schedule;

import java.util.Map;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.OperateLogService;


public class UserOnlineTimeUpdateMapEvent extends ScheduleEvent {
    public final static int UPDATE_LIMIT_COUNT = 100; //一次更新的用户数
    private Map<Long, Integer> map;

    public UserOnlineTimeUpdateMapEvent(Map<Long, Integer> m) {
        super(0);
        this.map = m;
    }

    @Override
    public void exec() {
        try {
            LoggerService.debug("user online time update event running, need update {} user data!", map.size());
            OperateLogService.instance.logDayOnlineTime(map, UPDATE_LIMIT_COUNT);
            if (map.size() > 0) {
                ScheduleEventManager.instance.submit(new UserOnlineTimeUpdateMapEvent(map));
            }
        } catch (Exception e) {
            LoggerService.error("", e);
        }
    }
}
