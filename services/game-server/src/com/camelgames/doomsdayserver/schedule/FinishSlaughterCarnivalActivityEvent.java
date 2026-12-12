package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.bean.activity.ActivitySlaughterCarnivalState;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.SlaughterCarnivalActivityService;
import com.camelgames.tools.Time;

public class FinishSlaughterCarnivalActivityEvent extends ScheduleEvent {
    long activityId;

    public FinishSlaughterCarnivalActivityEvent(long activityId, long delay) {
        super(delay);
        this.activityId = activityId;
    }

    @Override
    public String getId() {
        return String.format("%s%d", this.getClass().getName(), activityId);
    }

    @Override
    public void exec() {
        ActivitySlaughterCarnivalState state = SlaughterCarnivalActivityService.instance.getSlaughterCarnivalState(activityId);
        if (state == null) {
            LoggerService.error("FinishSlaughterCarnivalActivityEvent. can not find state!id={}", activityId);
        } else if (state.isSendRankMail()) {
            LoggerService.error("FinishSlaughterCarnivalActivityEvent. already send mail!id={}", activityId);
        } else if (Time.nowInt() < state.getFinishTime()) {
            long delay = Math.max(0, state.getFinishTime() * 1000L - Time.nowLong() + 5 * 60 * 1000L);
            ScheduleEventManager.instance.submit(new FinishSlaughterCarnivalActivityEvent(activityId, delay));
            LoggerService.error("FinishSlaughterCarnivalActivityEvent. not finished! id={}, delaytime={}", activityId, delay);
        } else {
            SlaughterCarnivalActivityService.instance.finishRankReward(state);
        }
    }
}
