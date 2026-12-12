package com.camelgames.doomsdayserver.merge.schedule.impl;

import com.camelgames.doomsdayserver.merge.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.merge.service.MergeTask;

public class MergeTaskEvent extends ScheduleEvent{
    MergeTask mergeTask;
    public MergeTaskEvent(MergeTask task){
        this.mergeTask = task;
    }
    @Override
    public void exec() {
        mergeTask.exec();
    }

}
