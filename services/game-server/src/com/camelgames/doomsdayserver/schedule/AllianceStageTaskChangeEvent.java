package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.bean.AllianceStageTask;
import com.camelgames.doomsdayserver.service.AllianceStageTaskService;

public class AllianceStageTaskChangeEvent extends ScheduleEvent {
    private AllianceStageTask task;
    private long current;

    public AllianceStageTaskChangeEvent(AllianceStageTask task,long current, long delay) {
        super(delay);
        this.task = task;
        this.current = current;
    }

    public AllianceStageTaskChangeEvent(AllianceStageTask task,long current) {
        this(task,current, 0);
    }

    @Override
    public void exec() {
       task.setCurrentValue(current);
       AllianceStageTaskService.instance.updateTask(task);
    }

    @Override
    public String getId() {
        return "alli_stage_task_change_" + task.getId();
    }

}