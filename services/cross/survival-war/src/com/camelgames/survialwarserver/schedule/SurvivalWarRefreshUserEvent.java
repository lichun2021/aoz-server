package com.camelgames.survialwarserver.schedule;

import java.util.List;

import com.camelgames.survialwarserver.Bootstrap;
import com.camelgames.survialwarserver.world.WorldSurvivalUserManager;
import com.camelgames.tools.Time;

public class SurvivalWarRefreshUserEvent extends SurvivalScheduleEvent {

    private long userId;

    public SurvivalWarRefreshUserEvent(long userId) {
        super(Time.Second * 3);
        this.userId = userId;
    }

    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            return;
        }
        WorldSurvivalUserManager.getInstance().refreshUser(userId);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.userId;
    }

    public static void submitEvent(List<Long> userIds) {
        for (long userId : userIds) {
            SurvivalWarRefreshUserEvent ent = new SurvivalWarRefreshUserEvent(userId);
            if (SurvivalScheduleEventManager.instance.hasFuture(ent.getId())) {
                continue;
            }
            SurvivalScheduleEventManager.instance.submit(ent);
        }
    }

}
