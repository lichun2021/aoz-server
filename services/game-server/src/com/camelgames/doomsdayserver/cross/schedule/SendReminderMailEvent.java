package com.camelgames.doomsdayserver.cross.schedule;

import com.camelgames.doomsdayserver.cross.manager.ReminderMailManager;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.Time;

public class SendReminderMailEvent extends ScheduleEvent {

    private long warId;

    public SendReminderMailEvent(Long warId, long declareTime) {
        super(declareTime - Time.nowLong() - 5 * Time.Minute);
        this.warId = warId;
    }

    @Override
    public void exec() {
        try {
            ReminderMailManager.sendReminderMail(warId);
        } catch (Exception e) {
            LoggerService.error(this.getId() + "  error " + e.getMessage());
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.warId;
    }

    public static void submitEvent(long warId, long declareTime) {
        SendReminderMailEvent event = new SendReminderMailEvent(warId, declareTime);
        if (ScheduleEventManager.instance.hasFuture(event.getId()))
            return;
        ScheduleEventManager.instance.submit(event);
    }

}
