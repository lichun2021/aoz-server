package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.service.WeekCardVipService;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;

public class RefreshWeekCardDailyRewardTimeEvent extends ScheduleEvent {

    private long userId;

    public RefreshWeekCardDailyRewardTimeEvent(long userId, long finishTime) {
        super(Time.nowLong() - finishTime);
        this.userId = userId;
    }

    @Override
    public void exec() {
        if (!WorldUserManager.getInstance().isLocalUser(userId)) {
            return;
        }
        WeekCardVipService.instance.updateWeekCardVip(userId);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + userId;
    }

    public static void submitEvent(long userId, long finishTime) {
        ScheduleEventManager.instance.submit(new RefreshWeekCardDailyRewardTimeEvent(userId, finishTime));
    }

}
