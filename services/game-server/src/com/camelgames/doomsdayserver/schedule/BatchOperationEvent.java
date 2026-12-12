package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.service.BatchOperationService;


public class BatchOperationEvent extends ScheduleEvent {

    public BatchOperationEvent() {
        super(0);
    }

    @Override
    public void exec() {
        if (Bootstrap.isStarted()) {
            BatchOperationService.instance.exec();
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
