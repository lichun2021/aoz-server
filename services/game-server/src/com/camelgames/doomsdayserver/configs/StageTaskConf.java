package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.alibaba.fastjson.JSONObject;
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

    public static StageTaskConf fromJson(JSONObject obj, StageTaskConf fallback, int remapMode) {
        StageTaskConf c = new StageTaskConf();
        c.taskId = obj.getIntValue("id");
        c.groupId = obj.getIntValue("gr");
        c.open = obj.getIntValue("o");
        c.end = obj.getIntValue("e");
        c.go = obj.getIntValue("g");
        if (fallback != null) {
            c.cityLevel = fallback.cityLevel;
            c.requireType = fallback.requireType;
            c.targetGid = fallback.targetGid;
            c.targetLevel = fallback.targetLevel;
            c.targetCount = fallback.targetCount;
            c.guide = fallback.guide;
            c.taskRewards = Lists.newArrayList(fallback.taskRewards);
            c.groupRewards = Lists.newArrayList(fallback.groupRewards);
            c.confVersion = fallback.confVersion;
        } else {
            c.cityLevel = 1;
            c.requireType = StageTaskType.TLOZBlock.id();
            c.targetGid = 0;
            c.targetLevel = 1;
            c.targetCount = 1;
            c.guide = "";
            c.taskRewards = ConfUtil.parseRewardStr("67174409,0,2000;67174403,0,2000;");
            c.groupRewards = Lists.newArrayList();
            c.confVersion = 1;
        }
        // remapMode: 1 = TLOUS(c3), 2 = TLOZ/TLOZHERO(c4/c5)
        if (remapMode == 1 && c.requireType == StageTaskType.NewMiniGameLevel.id()) {
            c.requireType = StageTaskType.TLOUSLevel.id();
        } else if (remapMode == 2 && (fallback == null || c.requireType == StageTaskType.NewMiniGameLevel.id())) {
            c.requireType = StageTaskType.TLOZBlock.id();
            c.targetCount = 1;
            switch (c.taskId) {
                case 1010: c.targetLevel = 1; break;
                case 1060: c.targetLevel = 2; break;
                case 2050: c.targetLevel = 3; break;
                case 2060: c.targetLevel = 4; break;
                case 3060: c.targetLevel = 5; break;
                case 4050: c.targetLevel = 6; break;
                case 5050: c.targetLevel = 7; break;
                case 7050: c.targetLevel = 8; break;
                case 9050: c.targetLevel = 9; break;
                case 11050: c.targetLevel = 10; break;
                case 13050: c.targetLevel = 11; break;
                default: if (c.targetLevel <= 0) c.targetLevel = 1; break;
            }
        }
        c.getTaskType();
        return c;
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
