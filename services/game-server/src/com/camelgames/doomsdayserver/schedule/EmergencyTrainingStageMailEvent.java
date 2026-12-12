package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.bean.activity.ActivityEmergencyTrainingState;
import com.camelgames.doomsdayserver.configs.EmergencyTrainingActivityConf;
import com.camelgames.doomsdayserver.service.EmergencyTrainingActivityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.EmergencyTrainingActivityManager;
import com.camelgames.tools.Time;

public class EmergencyTrainingStageMailEvent extends ScheduleEvent {

    private final long activityId;

    public EmergencyTrainingStageMailEvent(long activityId, long delay) {
        super(delay);
        this.activityId = activityId;
    }

    @Override
    public String getId() {
        return String.format("%s_%d", this.getClass().getName(), activityId);
    }

    @Override
    public void exec() {
        ActivityEmergencyTrainingState state = EmergencyTrainingActivityService.instance.getActivityState(this.activityId);
        if (state == null) {
            LoggerService.debug("EmergencyTrainingStageMailEvent activity id {} ActivityEmergencyTrainingState is null.", activityId);
            return;
        }
        if (state.getMailStageRewardTime() > 0) {
            return;
        }
        EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getConfById(activityId);
        if (activityConf == null) {
            LoggerService.debug("EmergencyTrainingStageMailEvent activity id {} EmergencyTrainingActivityConf is null.", activityId);
            return;
        }
        state.setMailStageRewardTime(Time.nowLong());
        EmergencyTrainingActivityService.instance.update(state);
        long begin = Time.nowLong();
        EmergencyTrainingActivityService.instance.sendStageRewardMail(this.activityId);
        LoggerService.debug("EmergencyTrainingStageMailEvent activity id {} send mail cost {}ms.", activityId, Time.nowLong() - begin);
    }

    @Override
    public void onFailed(Throwable e) {
        LoggerService.debug("EmergencyTrainingStageMailEvent failed");
        ScheduleEventManager.instance.submit(new EmergencyTrainingStageMailEvent(this.activityId, 5 * Time.Minute));
    }
}
