package com.camelgames.doomsdayserver.bean.activity.common;

import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class AllianceBountyTaskConf extends MessageBase {
    public String bountyTaskId;
    public String bountyTaskTypeId;
    public int star;
    public int requirement;
    public int bounty;
    public int weight;
    public int taskTime;
    public long jumpId;
    public int refreshInterval;
    
    public AllianceBountyTaskConf() {}
    
    public AllianceBountyTaskConf(Row row) {
        bountyTaskId = row.getCellByName("bountyTaskID").getString();
        bountyTaskTypeId = row.getCellByName("bountyTaskTypeID").getString();
        star = row.getCellByName("starRating").getInt();
        requirement = row.getCellByName("requirement").getInt();
        bounty = row.getCellByName("bounty").getInt();
        weight = row.getCellByName("weight").getInt();
        taskTime = row.getCellByName("time").getInt(54000);
        jumpId = row.getCellByName("taskJumpID").getLong(117440532);
        refreshInterval = row.getCellByName("refreshIntervalCount").getInt(60);
    }
    
    @MessageField(name = "tid", comments = "赏金任务类型id")
    public String getTaskId() {
        return bountyTaskId;
    }
    
    @MessageField(name = "ty", comments = "赏金任务类型id")
    public String getTaskTypeId() {
        return bountyTaskTypeId;
    }
    
    @MessageField(name = "star", comments = "任务的星级")
    public int getStar() {
        return star;
    }
    
    @MessageField(name = "req", comments = "任务目标")
    public int getRequirement() {
        return requirement;
    }
    
    @MessageField(name = "b", comments = "赏金")
    public int getBounty() {
        return bounty;
    }
    
    @MessageField(name = "w", comments = "权重")
    public int getWeight() {
        return weight;
    }
    
    @MessageField(name = "t", comments = "任务时限，单位秒")
    public int getTaskTime() {
        return taskTime;
    }
    
    @MessageField(name = "jump", comments = "任务跳转id")
    public long getTaskJumpId() {
        return jumpId;
    }
    
    public int getRefreshInterval() {
        return refreshInterval;
    }
}
