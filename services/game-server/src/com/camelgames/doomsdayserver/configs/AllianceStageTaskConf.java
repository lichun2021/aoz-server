package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.AllianceTaskType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class AllianceStageTaskConf extends MessageBase {

    private int taskId;
    private int groupId;
    private int cityLevel;
    private int requireType;
    private int targetGid;
    private int targetLevel;
    private int targetCount;
    private List<Reward> taskRewards = Lists.newArrayList();

    public void init(Row row) throws Exception {
        this.taskId = row.getCellByName("taskId").getInt();
        this.groupId = row.getCellByName("groupId").getInt();
        this.cityLevel = ConfUtil.getDataLevel(row.getCellByName("cityLevel").getInt());
        this.requireType = row.getCellByName("requireType").getInt();
        this.targetGid = row.getCellByName("targetGid").getInt(0);
        this.targetLevel = row.getCellByName("targetLevel").getInt(0);
        this.targetCount = row.getCellByName("targetCount").getInt(0);
        this.taskRewards = ConfUtil.parseRewardStr(row.getCellByName("taskRewards").getString());
        
        getTaskType();
    }

    @MessageField(name = "taskId")
    public int getTaskId() {
        return taskId;
    }

    @MessageField(name = "group_id")
    public int getGroupId() {
        return groupId;
    }

    @MessageField(name = "city_lv")
    public int getCityLevel() {
        return cityLevel;
    }

    @MessageField(name = "re_type")
    public int getRequireType() {
        return requireType;
    }

    @MessageField(name = "target_gid")
    public int getTargetGid() {
        return targetGid;
    }

    @MessageField(name = "tar_count")
    public int getTargetCount() {
        return targetCount;
    }


    @MessageField(name = "rewards")
    public List<Reward> getTaskRewards() {
        return taskRewards;
    }

    @MessageField(name = "target_lv")
    public int getTargetLevel() {
        return targetLevel;
    }

    public AllianceTaskType getTaskType() {
        return IdEnum.get(AllianceTaskType.class, this.requireType);
    }

}
