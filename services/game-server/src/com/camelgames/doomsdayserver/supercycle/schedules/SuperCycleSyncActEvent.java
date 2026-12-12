package com.camelgames.doomsdayserver.supercycle.schedules;

import java.util.List;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.activity.common.SuperCycleActivityManager;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleWar;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class SuperCycleSyncActEvent extends ScheduleEvent {

    private long warId;
    private long warTime;

    public SuperCycleSyncActEvent(long warId, long warTime) {
        super(warTime + Time.Second * 2 - Time.nowLong());
        this.warId = warId;
        this.warTime = warTime;
    }

    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            return;
        }
        List<Long> userIds = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : userIds) {
            SuperCycleActivityManager.instance.syncAct(userId);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.warId + "_" + this.warTime;
    }

    public static void submitEvent(SuperCycleWar war) {
        List<Long> list = Lists.newArrayList();
        list.add(war.getWeekStartTime());
        list.add(war.getPowerStartTime());
        list.add(war.getPowerEndTime());
        list.add(war.getRecruitStartTime());
        list.add(war.getRecruitEndTime());
        list.add(war.getFarmStartTime());
        list.add(war.getFarmEndTime());
        list.add(war.getNpcStartTime());
        list.add(war.getNpcEndTime());
        list.add(war.getKillStartTime());
        list.add(war.getKillEndTime());
        for (long time : list) {
            if (time < Time.nowLong()) {
                continue;
            }
            SuperCycleSyncActEvent ent = new SuperCycleSyncActEvent(war.getId(), time);
            if (ScheduleEventManager.instance.hasFuture(ent.getId())) {
                continue;
            }
            ScheduleEventManager.instance.submit(ent);
        }
    }

}
