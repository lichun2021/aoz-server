package com.camelgames.legendwarserver.schedule;

import com.camelgames.legendwarserver.world.WorldLegendLoader;

public class LegendWarLoadEvent extends LegendScheduleEvent {

    public LegendWarLoadEvent() {
        super(0);
    }

    @Override
    public void exec() {
        WorldLegendLoader.getInstance().load();
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}