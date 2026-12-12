package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.service.WorldStageService;

public class WorldMissionChangeProgressEvent extends ScheduleEvent {

    private long id;
    private long value;
    private boolean addValue;

    public WorldMissionChangeProgressEvent(long id, long value, boolean addValue) {
        super(0);
        this.id = id;
        this.value = value;
        this.addValue = addValue;
    }

    @Override
    public void exec() {
        WorldStageService.instance.changeWorldMission(id, value, addValue);
    }

    @Override
    public String getId() {
        return null;
    }

}