package com.camelgames.survialwarserver.schedule;

import com.camelgames.survialwarserver.world.WorldSurvivalLoader;

public class SurvivalWarLoadEvent extends SurvivalScheduleEvent {

    public SurvivalWarLoadEvent() {
        super(0);
    }

    @Override
    public void exec() {
        WorldSurvivalLoader.getInstance().load();
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}