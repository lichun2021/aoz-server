package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.bean.activity.common.RealmExciteActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserRealmExciteAct;
import com.camelgames.doomsdayserver.service.UserRealmExciteService;
import com.camelgames.doomsdayserver.service.activity.common.RealmExciteActivityManager;
import com.camelgames.tools.Time;

public class CheckRealmExciteActEvent extends ScheduleEvent {

    public CheckRealmExciteActEvent() {
        super(0);
    }

    @Override
    public void exec() {
        if (!Bootstrap.isStarted())
            return;
        RealmExciteActivityConf curAct = RealmExciteActivityManager.instance.getCurActs();
        if (curAct == null) {
            return;
        }
        long startTime = curAct.getBase().getBeginTime() * Time.Second;
        long endTime = curAct.getBase().getEndTime() * Time.Second;
        UserRealmExciteAct act = UserRealmExciteService.instance.findAct(curAct.getId());
        if (act == null) {
            act = new UserRealmExciteAct();
            act.setActivityId(curAct.getId());
            act.setStartTime(startTime);
            act.setEndTime(endTime);
            act.setStartTip(false);
            act.setRewardTip(false);
            UserRealmExciteService.instance.createAct(act);
        } else {
            if (startTime != act.getStartTime()) {
                act.setStartTime(startTime);
                UserRealmExciteService.instance.updateAct(act);
            }
            if (endTime != act.getEndTime()) {
                act.setEndTime(endTime);
                UserRealmExciteService.instance.updateAct(act);
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
