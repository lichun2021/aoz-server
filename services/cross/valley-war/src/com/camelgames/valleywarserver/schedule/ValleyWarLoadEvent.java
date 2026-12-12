package com.camelgames.valleywarserver.schedule;

import com.camelgames.valleywarserver.world.WorldValleyWarLoader;

public class ValleyWarLoadEvent extends ScheduleEvent {

    public ValleyWarLoadEvent() {
        super(0);
    }

    @Override
    public void exec() {
        try {
            WorldValleyWarLoader.instance.load();
        } catch (Exception exp) {

        } finally {
            ScheduleEventManager.instance.submit(new ValleyWarLoadEvent());
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
