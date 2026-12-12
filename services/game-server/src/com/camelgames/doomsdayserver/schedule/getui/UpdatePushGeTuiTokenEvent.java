package com.camelgames.doomsdayserver.schedule.getui;

import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.PushNotificationService;
import com.camelgames.tools.Time;

public class UpdatePushGeTuiTokenEvent extends ScheduleEvent {

    private long userId;
    private String geTuiToken;

    public UpdatePushGeTuiTokenEvent(long userId, String geTuiToken) {
        super(Time.Minute / 2);
        this.userId = userId;
        this.geTuiToken = geTuiToken;
    }

    @Override
    public void exec() {
        PushNotificationService.instance.updateGeTuiToken(userId, geTuiToken);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + userId;
    }

    public static void submitEvent(long userId, String apnToken) {
        UpdatePushGeTuiTokenEvent ent = new UpdatePushGeTuiTokenEvent(userId, apnToken);
        if (ScheduleEventManager.instance.hasFuture(ent.getId())) {
            return;
        }
        ScheduleEventManager.instance.submit(ent);
    }

}
