package com.camelgames.doomsdayserver.schedule.huawei;

import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.PushNotificationService;
import com.camelgames.tools.Time;

public class UpdatePushHuaWeiTokenEvent extends ScheduleEvent {

    private long userId;
    private String huaWeiToken;

    public UpdatePushHuaWeiTokenEvent(long userId, String huaWeiToken) {
        super(Time.Minute / 2);
        this.userId = userId;
        this.huaWeiToken = huaWeiToken;
    }

    @Override
    public void exec() {
        PushNotificationService.instance.updateHuaWeiToken(userId, huaWeiToken);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + userId;
    }

    public static void submitEvent(long userId, String apnToken) {
        com.camelgames.doomsdayserver.schedule.huawei.UpdatePushHuaWeiTokenEvent ent =
                new com.camelgames.doomsdayserver.schedule.huawei.UpdatePushHuaWeiTokenEvent(userId, apnToken);
        if (ScheduleEventManager.instance.hasFuture(ent.getId())) {
            return;
        }
        ScheduleEventManager.instance.submit(ent);
    }

}
