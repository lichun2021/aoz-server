package com.camelgames.doomsdayserver.spacewar.schedules;

import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.spacewar.SpaceWarDbToolManager;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceServerCycleGroup;

public class UpdateSpaceServerCycleGroupEvent extends ScheduleEvent {

    private int cycleGroupStartTime;

    public UpdateSpaceServerCycleGroupEvent(int cycleGroupStartTime) {
        super(0);
        this.cycleGroupStartTime = cycleGroupStartTime;
    }

    @Override
    public void exec() {
        SpaceServerCycleGroup group = SpaceWarDbToolManager.instance.findCycleGroup(ConstantConfig.server_id);
        if (group == null) {
            group = new SpaceServerCycleGroup();
            group.setId(ConstantConfig.server_id);
            group.setStartTime(cycleGroupStartTime);
            SpaceWarDbToolManager.instance.createCycleGroup(group);
        }
        if (group.getStartTime() != cycleGroupStartTime) {
            group.setStartTime(cycleGroupStartTime);
            SpaceWarDbToolManager.instance.updateCycleGroup(group);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
