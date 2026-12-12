package com.camelgames.doomsdayserver.configs.teamracing;

import com.camelgames.messages.MessageBase;

/**
 * @Title: BoxRewardWeight
 * @ClassName: com.camelgames.doomsdayserver.configs.teamracing.BoxRewardWeight.java
 * @Description: 宝箱撞击效果内容
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-07-05
 */
public class BoxRewardWeight extends MessageBase {
    private int rewardGid;
    private int rewardLevel;
    private int rewardNum;
    private int weight;

    public int getWeight() {
        return weight;
    }

    public void setWeight(int weight) {
        this.weight = weight;
    }

    public int getRewardGid() {
        return rewardGid;
    }

    public void setRewardGid(int rewardGid) {
        this.rewardGid = rewardGid;
    }

    public int getRewardLevel() {
        return rewardLevel;
    }

    public void setRewardLevel(int rewardLevel) {
        this.rewardLevel = rewardLevel;
    }

    public int getRewardNum() {
        return rewardNum;
    }

    public void setRewardNum(int rewardNum) {
        this.rewardNum = rewardNum;
    }
}
