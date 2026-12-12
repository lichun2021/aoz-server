package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.bean.activity.common.SlaughterCarnivalActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserSlaughterCarnivalActivity;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.SlaughterCarnivalActivityService;
import com.camelgames.doomsdayserver.service.activity.common.SlaughterCarnivalActivityManager;
import com.camelgames.tools.Time;

public class FinishSlaughterCarnivalCureHintEvent extends ScheduleEvent {

    private long userId;
    private long activityId;

    public FinishSlaughterCarnivalCureHintEvent(long userId, long activityId, long delay) {
        super(delay);
        this.userId = userId;
        this.activityId = activityId;
    }

    @Override
    public void exec() {
        SlaughterCarnivalActivityConf conf = SlaughterCarnivalActivityManager.instance.getActivity(activityId);
        if (conf == null) {
            LoggerService.debug("FinishSlaughterCarnivalCureHintEvent, can not find activity! id={}", activityId);
        } else {
            UserSlaughterCarnivalActivity userSlaughter = SlaughterCarnivalActivityService.instance.findUserSlaughterInfo(userId, activityId);
            if (userSlaughter.getCureMap().size() > 0 && userSlaughter.getCureFinishTime() < Time.nowLong()) {
                SlaughterCarnivalActivityManager.instance.sendActivity(conf, AccountService.instance.getUserInfo(userId));
                LoggerService.debug("FinishSlaughterCarnivalCureHintEvent, success send hint!user={}", userId);
            } else {
                LoggerService.debug("FinishSlaughterCarnivalCureHintEvent, no need send hint!user={}, curemapsize={}, finishtime={}, now={}", userId,
                        userSlaughter.getCureMap().size(), userSlaughter.getCureFinishTime(), Time.nowLong());
            }
        }
    }

    @Override
    public String getId() {
        return FinishSlaughterCarnivalCureHintEvent.class.getSimpleName() + "_" + userId + "_" + activityId;
    }
}
