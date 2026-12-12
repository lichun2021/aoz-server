package com.camelgames.doomsdayserver.service.activity.common;

public class AllianceBountyStat {
    private long activityId;
    private String taskId;
    private String taskTypeId;
    private int taskBounty;
    private int taskTime;
    private int processType;
    
    public AllianceBountyStat(long activityId, String taskId, String taskTypeId, int taskBounty, int taskTime, int processType) {
        this.activityId = activityId;
        this.taskId = taskId;
        this.taskTypeId = taskTypeId;
        this.taskBounty = taskBounty;
        this.taskTime = taskTime;
        this.processType = processType;
    }
    
    public long getActivityId() {
        return activityId;
    }
    
    public String getTaskId() {
        return taskId;
    }
    
    public String getTaskTypeId() {
        return taskTypeId;
    }
    
    public int getTaskBounty( ) {
        return taskBounty;
    }
    
    public int getTaskTime() {
        return taskTime;
    }
    
    public int getProcessType() {
        return processType;
    }
}
