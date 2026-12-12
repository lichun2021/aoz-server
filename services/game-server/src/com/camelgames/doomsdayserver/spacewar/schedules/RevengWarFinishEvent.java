package com.camelgames.doomsdayserver.spacewar.schedules;

import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.spacewar.SpaceWarFightService;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceWar;
import com.camelgames.tools.Time;

public class RevengWarFinishEvent extends ScheduleEvent {

    private long warId;

    public RevengWarFinishEvent(long warId, long finishTime) {
        super(finishTime - Time.nowLong());
        this.warId = warId;
    }

    @Override
    public void exec() {
        SpaceWarFightService.instance.updateView();
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.warId;
    }

    public static void submitEvent(SpaceWar war) {
        RevengWarFinishEvent event = new RevengWarFinishEvent(war.getId(), war.getFinishTime() + GlobalConf.instance.getStRevengeTime() * Time.Second);
        if (ScheduleEventManager.instance.hasFuture(event.getId()))
            return;
        ScheduleEventManager.instance.submit(event);
    }

}
