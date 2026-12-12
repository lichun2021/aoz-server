package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.bean.activity.ActivitySlaughterCarnivalState;
import com.camelgames.doomsdayserver.bean.activity.common.SlaughterCarnivalActivityConf;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.SlaughterCarnivalActivityService;
import com.camelgames.doomsdayserver.service.activity.common.SlaughterCarnivalActivityManager;
import com.camelgames.tools.Time;

public class ReturnSlaughterCarnivalSoldierEvent extends ScheduleEvent {
    long activityId;

    public ReturnSlaughterCarnivalSoldierEvent(long activityId, long delay) {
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
            LoggerService.error("ReturnSlaughterCarnivalSoldierEvent. can not find state!id={}", activityId);
        } else if (state.isReturnWoundSoldier()) {
            LoggerService.error("ReturnSlaughterCarnivalSoldierEvent. already send mail!id={}", activityId);
        } else {
            SlaughterCarnivalActivityConf conf = SlaughterCarnivalActivityManager.instance.getActivity(activityId);
            if (conf == null) {
                LoggerService.error("ReturnSlaughterCarnivalSoldierEvent. can not find conf!id={}", activityId);
                return;
            }
            if (Time.nowInt() < conf.getViewEndTime()) {
                long delay = Math.max(0, conf.getViewEndTime() * 1000L - Time.nowLong() + 1 * Time.Minute);
                ScheduleEventManager.instance.submit(new ReturnSlaughterCarnivalSoldierEvent(activityId, delay));
                LoggerService.error("ReturnSlaughterCarnivalSoldierEvent. not finished! id={}, delaytime={}", activityId, delay);
            } else {
                SlaughterCarnivalActivityService.instance.returnWoundSoldiers(state);
                if (state.isReturnWoundSoldier()) {
                    LoggerService.debug("finish ReturnSlaughterCarnivalSoldier! id={}", activityId);
                } else {
                    LoggerService.debug("not finish ReturnSlaughterCarnivalSoldier, need more time! id={}", activityId);
                    ScheduleEventManager.instance.submit(new ReturnSlaughterCarnivalSoldierEvent(activityId, 5 * Time.Minute));
                }
            }
        }
    }
}
