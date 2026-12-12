package com.camelgames.doomsdayserver.schedule;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.bean.activity.ActivityBattlePassState;
import com.camelgames.doomsdayserver.service.BattlePassService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.Time;

public class FinishBattlePassActivityEvent extends ScheduleEvent {
    long activityId;
    List<Long> userIdList = null;

    public FinishBattlePassActivityEvent(long activityId, long delay, List<Long> userIds) {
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
        LoggerService.debug("start FinishBattlePassActivityEvent. id={}", activityId);
        ActivityBattlePassState state = BattlePassService.instance.getBattlePassState(activityId);
        if (state == null) {
            LoggerService.error("FinishBattlePassActivityEvent. can not find state!id={}", activityId);
        } else if (state.isSendMail()) {
            LoggerService.error("FinishBattlePassActivityEvent. already send mail!id={}", activityId);
        } else if (Time.nowInt() < state.getEndTime()) {
            long delay = Math.max(0, state.getEndTime() * 1000L - Time.nowLong() + 5 * 60 * 1000L);
            ScheduleEventManager.instance.submit(new FinishBattlePassActivityEvent(activityId, delay, userIdList));
            LoggerService.error("FinishBattlePassActivityEvent. not finished! id={}, delaytime={}", activityId, delay);
        } else {
            userIdList = BattlePassService.instance.finishActivity(state, userIdList);
            if (!state.isSendMail()) {
                ScheduleEventManager.instance.submit(new FinishBattlePassActivityEvent(activityId, 100L, userIdList));
            }
        }
    }
}
