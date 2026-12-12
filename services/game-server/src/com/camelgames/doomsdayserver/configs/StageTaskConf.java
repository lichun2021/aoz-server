package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.StageTaskType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class StageTaskConf extends MessageBase {

    private int taskId;
    private int groupId;
    private int cityLevel;
    private int requireType;
    private int targetGid;
    private int targetLevel;
    private int targetCount;
    private String guide;
    private List<Reward> taskRewards = Lists.newArrayList();
    private List<Reward> groupRewards = Lists.newArrayList();
    private int confVersion;
    private int open;
    private int end;
    private int go;

    public void init(Row row) throws Exception {
        this.taskId = row.getCellByName("taskId").getInt();
        this.groupId = row.getCellByName("groupId").getInt();
        this.cityLevel = ConfUtil.getDataLevel(row.getCellByName("cityLevel").getInt());
        this.requireType = row.getCellByName("requireType").getInt();
        this.targetGid = row.getCellByName("targetGid").getInt(0);
        this.targetLevel = row.getCellByName("targetLevel").getInt(0);
        this.targetCount = row.getCellByName("targetCount").getInt(0);
        this.guide = row.getCellByName("guide").getString();
        this.taskRewards = ConfUtil.parseRewardStr(row.getCellByName("taskRewards").getString());
        this.groupRewards = ConfUtil.parseRewardStr(row.getCellByName("groupRewards").getString());
        this.confVersion = row.getCellByName("confVersion").getInt(0);
        this.open = row.getCellByName("open").getInt(0);
        this.end = row.getCellByName("end").getInt(0);
        this.go = row.getCellByName("go").getInt(0);
        
        getTaskType();
    }

    @MessageField(name = "id")
    public int getTaskId() {
        return taskId;
    }

    @MessageField(name = "gr")
    public int getGroupId() {
        return groupId;
    }

    public int getCityLevel() {
        return cityLevel;
    }

    public int getRequireType() {
        return requireType;
    }

    public int getTargetGid() {
        return targetGid;
    }

    public int getTargetCount() {
        return targetCount;
    }

    public String getGuide() {
        return guide;
    }

    public List<Reward> getTaskRewards() {
        return taskRewards;
    }

    public int getTargetLevel() {
        return targetLevel;
    }
    
    public int getConfVersion() {
        return confVersion;
    }

    @MessageField(name = "o")
    public int getOpen() {
        return open;
    }

    @MessageField(name = "e")
    public int getEnd() {
        return end;
    }

    @MessageField(name = "g")
    public int getGo() {
        return go;
    }

    public List<Reward> getGroupRewards() {
        return groupRewards;
    }

    public StageTaskType getTaskType() {
        return IdEnum.get(StageTaskType.class, this.requireType);
    }

}
