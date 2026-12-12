package com.camelgames.expeditionwarserver.schedule;

import com.camelgames.expeditionwarserver.world.WorldExpeditionLoader;

public class ExpeditionWarLoadEvent extends ExpeditionScheduleEvent {

    public ExpeditionWarLoadEvent() {
        super(0);
    }

    @Override
    public void exec() {
        WorldExpeditionLoader.getInstance().load();
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}