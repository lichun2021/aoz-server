package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.bean.activity.ActivitySurpriseBoxState;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.SurpriseBoxService;
import com.camelgames.tools.Time;

import java.util.ArrayList;
import java.util.List;

public class FinishSurpriseBoxActivityEvent extends ScheduleEvent {

    long activityId;
    List<Long> userIdList = null;

    public FinishSurpriseBoxActivityEvent(long activityId, long delay, List<Long> userIds) {
        super(delay);
        this.activityId = activityId;
        if (userIds != null) {
            userIdList = new ArrayList<Long>(userIds);
        }
    }

    @Override
    public String getId() {
        return String.format("%s%d", this.getClass().getName(), activityId);
    }

    @Override
    public void exec() {
        LoggerService.debug("start FinishSurpriseBoxActivityEvent. id={}", activityId);
        ActivitySurpriseBoxState state = SurpriseBoxService.getInstance().getActivityState(activityId);
        if (state == null) {
            LoggerService.error("FinishSurpriseBoxActivityEvent. can not find state!id={}", activityId);
        } else if (state.isSendMail()) {
            LoggerService.error("FinishSurpriseBoxActivityEvent. already send mail!id={}", activityId);
        } else if (Time.nowInt() < state.getEndTime()) {
            long delay = Math.max(0, state.getEndTime() * 1000L - Time.nowLong() + 1 * 60 * 1000L);
            ScheduleEventManager.instance.submit(new FinishSurpriseBoxActivityEvent(activityId, delay, userIdList));
            LoggerService.error("FinishSurpriseBoxActivityEvent. not finished! id={}, delaytime={}", activityId, delay);
        } else {
            userIdList = SurpriseBoxService.getInstance().finishActivity(state, userIdList);
            if (!state.isSendMail()) {
                ScheduleEventManager.instance.submit(new FinishSurpriseBoxActivityEvent(activityId, 100L, userIdList));
            }
        }
    }
}
