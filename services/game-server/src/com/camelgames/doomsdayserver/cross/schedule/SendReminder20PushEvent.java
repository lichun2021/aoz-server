package com.camelgames.doomsdayserver.cross.schedule;

import com.camelgames.doomsdayserver.cross.manager.ReminderMailManager;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.Time;

public class SendReminder20PushEvent extends ScheduleEvent {

    private long warId;

    public SendReminder20PushEvent(Long warId, long declareTime) {
        super(declareTime - Time.nowLong() - 20 * Time.Minute);
        this.warId = warId;
    }

    @Override
    public void exec() {
        try {
            ReminderMailManager.sendReminder20Push(warId);
        } catch (Exception e) {
            LoggerService.error(this.getId() + "  error " + e.getMessage());
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.warId;
    }

    public static void submitEvent(long warId, long declareTime) {
        SendReminder20PushEvent event = new SendReminder20PushEvent(warId, declareTime);
        if (ScheduleEventManager.instance.hasFuture(event.getId()))
            return;
        ScheduleEventManager.instance.submit(event);
    }

}
