package com.camelgames.royalwarserver.schedule;

import com.camelgames.royalwarserver.world.WorldRoyalLoader;

public class RoyalWarLoadEvent extends RoyalScheduleEvent {

    public RoyalWarLoadEvent() {
        super(0);
    }

    @Override
    public void exec() {
        WorldRoyalLoader.getInstance().load();
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }
}
