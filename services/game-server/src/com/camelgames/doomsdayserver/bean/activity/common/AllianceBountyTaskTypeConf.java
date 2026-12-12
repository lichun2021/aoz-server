package com.camelgames.doomsdayserver.bean.activity.common;

import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class AllianceBountyTaskTypeConf extends MessageBase {
    private String taskTypeId;
    private String taskTextId;
    private String taskDetailId;
    private String taskPicId;
    private float decay;
    
    public AllianceBountyTaskTypeConf() {}
    
    public AllianceBountyTaskTypeConf(Row row) {
        taskTypeId = row.getCellByName("taskTypeID").getString();
        taskTextId = row.getCellByName("text_taskType_id").getString();
        taskDetailId = row.getCellByName("text_taskDetail_id").getString();
        taskPicId = row.getCellByName("pic_taskType_id").getString();
        decay = row.getCellByName("weightDecay").getFloat();
    }
    
    @MessageField(name = "ty", comments = "赏金任务类型id")
    public String getTaskTypeId() {
        return taskTypeId;
    }
    
    @MessageField(name = "txt", comments = "任务类型文本id")
    public String getTaskTextId() {
        return taskTextId;
    }
    
    @MessageField(name = "det", comments = "任务描述")
    public String getTaskDetailId() {
        return taskDetailId;
    }
    
    @MessageField(name = "pic", comments = "插图")
    public String getTaskPicId() {
        return taskPicId;
    }
    
    public float getDecay() {
        return decay;
    }
}
