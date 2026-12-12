package com.camelgames.doomsdayserver.bean.activity.cycle;

import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;

public class SubActivityRuleConf {
    private int taskId;
    private int taskLevel;
    private int userMinLevel;
    private int userMaxLevel;
    private int time;
    private SubActivityRewardConf[] rewards = new SubActivityRewardConf[3];

    public SubActivityRuleConf(Row row) {
        this.taskId = row.getCellByName("id").getInt();
        this.taskLevel = row.getCellByName("task_level").getInt();
        this.userMinLevel = row.getCellByName("user_min_level").getInt()-1;
        this.userMaxLevel = row.getCellByName("user_max_level").getInt()-1;
        this.rewards[0] = new SubActivityRewardConf(row.getCellByName("target1").getInt(), ConfUtil.parseRewardStr(row.getCellByName("reward1").getString()));
        this.rewards[1] = new SubActivityRewardConf(row.getCellByName("target2").getInt(), ConfUtil.parseRewardStr(row.getCellByName("reward2").getString()));
        this.rewards[2] = new SubActivityRewardConf(row.getCellByName("target3").getInt(), ConfUtil.parseRewardStr(row.getCellByName("reward3").getString()));

    }

    public SubActivityRewardConf getSubActivityRewardConf(int value) {
        SubActivityRewardConf result = null;
        for (SubActivityRewardConf rewardConf : rewards) {
            if (value >= rewardConf.getTarget()) {
                result = rewardConf;
            }
        }
        return result;
    }

    public int getSubActivityRewardConfIndex(int value) {
        int result = -1;
        for (int i = 0; i < rewards.length; i++) {
            SubActivityRewardConf rewardConf = rewards[i];
            if (value >= rewardConf.getTarget()) {
                result = i;
            }
        }
        return result;
    }

    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public int getTaskLevel() {
        return taskLevel;
    }

    public void setTaskLevel(int taskLevel) {
        this.taskLevel = taskLevel;
    }

    public int getUserMinLevel() {
        return userMinLevel;
    }

    public void setUserMinLevel(int userMinLevel) {
        this.userMinLevel = userMinLevel;
    }

    public int getUserMaxLevel() {
        return userMaxLevel;
    }

    public void setUserMaxLevel(int userMaxLevel) {
        this.userMaxLevel = userMaxLevel;
    }

    public int getTime() {
        return time;
    }

    public void setTime(int time) {
        this.time = time;
    }

    public SubActivityRewardConf[] getRewards() {
        return rewards;
    }

    public void setRewards(SubActivityRewardConf[] rewards) {
        this.rewards = rewards;
    }

}
