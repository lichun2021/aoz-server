package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class UserTaskConf extends MessageBase {
    private int taskId;
    private int preTaskId;
    private int order;
    private int requireType;
    private int belongType;
    private int targetGid;
    private int targetCount;
    private int taskLine;
    private String desc;
    private int guide;
    private int stageTask;
    private List<Reward> rewards = new ArrayList<Reward>();

    public UserTaskConf() {

    }

    public void init(Row row) {
        taskId = row.getCellByName("taskId").getInt();
        preTaskId = row.getCellByName("preTaskId").getInt();
        order = row.getCellByName("order").getInt();
        requireType = row.getCellByName("requireType").getInt();
        belongType = row.getCellByName("belongType").getInt();
        targetGid = row.getCellByName("targetGid").getInt(0);
        targetCount = row.getCellByName("targetCount").getInt(0);
        taskLine = row.getCellByName("taskLine").getInt();
        desc = row.getCellByName("desc").getString();
        for (int i = 1; i <= 10; i++) {
            int rid = row.getCellByName("rewardGid" + i).getInt(0);
            if (rid > 0) {
                int rcount = row.getCellByName("rewardAmount" + i).getInt(0);
                int rlevel = ConfUtil.getDataLevel(row.getCellByName("rewardLvl" + i).getInt(0));
                this.rewards.add(new Reward(rid, rlevel, rcount));
            }
        }
        guide = row.getCellByName("guide").getInt(0);
        stageTask = row.getCellByName("stageTask").getInt(0);
    }

    @MessageField(name = "tid")
    public int getTaskId() {
        return taskId;
    }

    public int getPreTaskId() {
        return preTaskId;
    }

    @MessageField(name = "ord")
    public int getOrder() {
        return order;
    }

    @MessageField(name = "rt")
    public int getRequireType() {
        return requireType;
    }

    @MessageField(name = "bt")
    public int getBelongType() {
        return belongType;
    }

    @MessageField(name = "tgid")
    public int getTargetGid() {
        return targetGid;
    }

    @MessageField(name = "tc")
    public int getTargetCount() {
        return targetCount;
    }

    public String getDesc() {
        return desc;
    }

    @MessageField(name = "tl")
    public int getTaskLine() {
        return taskLine;
    }

    @MessageField(name = "rws")
    public List<Reward> getRewards() {
        return rewards;
    }

    @MessageField(name = "g")
    public int getGuide() {
        return this.guide;
    }

    @MessageField(name = "s_t")
    public int getStageTask() {
        return stageTask;
    }

}
