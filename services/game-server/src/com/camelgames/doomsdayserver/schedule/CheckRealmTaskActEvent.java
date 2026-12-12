package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.bean.activity.common.RealmTaskActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserRealmTaskAct;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.service.UserRealmTaskService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.activity.common.RealmTaskActivityManager;
import com.camelgames.tools.Time;

public class CheckRealmTaskActEvent extends ScheduleEvent {

    public CheckRealmTaskActEvent() {
        super(0);
    }

    @Override
    public void exec() {
        if (!Bootstrap.isStarted() || ConstantConfig.server_id == 0)
            return;
        int openServerTime = ActivityConfManager.instance.getServerLoopOpenTime();
        if (openServerTime == 0) {
            return;
        }
        long openTime = openServerTime * Time.Second;
        long now = Time.nowLong();
        if (now < openTime) {
            return;
        }
        List<RealmTaskActivityConf> curActs = RealmTaskActivityManager.instance.getCurActs();
        for (RealmTaskActivityConf curAct : curActs) {
            int days = (int) ((now - openTime) / Time.Day);
            days = Math.max(days, 1);
            UserRealmTaskAct act = UserRealmTaskService.instance.findAct(curAct.getId());
            if (act == null) {
                act = new UserRealmTaskAct();
                act.setActivityId(curAct.getId());
                act.setDays(days);
                UserRealmTaskService.instance.createAct(act);
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
