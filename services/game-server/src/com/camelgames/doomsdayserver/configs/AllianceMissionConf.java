package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.google.common.collect.Lists;

public class AllianceMissionConf {

    private int gid;
    private int taskType;
    private String iconGid;
    private float target1;
    private List<Reward> reward1 = Lists.newArrayList();
    private float target2;
    private List<Reward> reward2 = Lists.newArrayList();
    private float target3;
    private List<Reward> reward3 = Lists.newArrayList();

    public AllianceMissionConf() {

    }

    public void init(Row row) {
        this.gid = row.getCellByName("gid").getInt();
        this.taskType = row.getCellByName("taskType").getInt();
        this.iconGid = row.getCellByName("iconGid").getString();
        this.target1 = row.getCellByName("target1").getFloat();
        this.reward1 = ConfUtil.parseRewardStr(row.getCellByName("reward1").getString());
        this.target2 = row.getCellByName("target2").getFloat();
        this.reward2 = ConfUtil.parseRewardStr(row.getCellByName("reward2").getString());
        this.target3 = row.getCellByName("target3").getFloat();
        this.reward3 = ConfUtil.parseRewardStr(row.getCellByName("reward3").getString());
    }

    public int getGid() {
        return gid;
    }

    public int getTaskType() {
        return taskType;
    }

    public String getIconGid() {
        return iconGid;
    }

    public float getTarget1() {
        return target1;
    }

    public List<Reward> getReward1() {
        return reward1;
    }

    public float getTarget2() {
        return target2;
    }

    public List<Reward> getReward2() {
        return reward2;
    }

    public float getTarget3() {
        return target3;
    }

    public List<Reward> getReward3() {
        return reward3;
    }

}
