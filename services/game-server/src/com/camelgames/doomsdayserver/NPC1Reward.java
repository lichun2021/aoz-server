package com.camelgames.doomsdayserver;

import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.google.common.collect.Lists;

public class NPC1Reward {

    private List<Reward> normalReward = Lists.newArrayList(); // 常规奖励
    private List<Reward> extraRewards = Lists.newArrayList(); // 领地奖励
    private List<Reward> firstKillReward = Lists.newArrayList(); // 首杀奖励
    private List<Reward> activityReward = Lists.newArrayList(); // 活动奖励
    private boolean firstKill = false;

    public NPC1Reward(List<Reward> normalReward, List<Reward> extraRewards, List<Reward> firstKillReward, boolean firstKill,List<Reward> activityReward) {
        this.normalReward = normalReward;
        this.extraRewards = extraRewards;
        this.firstKillReward = firstKillReward;
        this.firstKill = firstKill;
        this.activityReward = activityReward;
    }

    public List<Reward> getExtraReward() {
        return Collections.unmodifiableList(extraRewards);
    }

    public List<Reward> getFirstKillReward() {
        return Collections.unmodifiableList(firstKillReward);
    }

    public List<Reward> getNormalReward() {
        return Collections.unmodifiableList(normalReward);
    }

    public List<Reward> getActivityReward() {
        return activityReward;
    }

    public void setActivityReward(List<Reward> activityReward) {
        this.activityReward = activityReward;
    }

    public boolean isFirstKill() {
        return firstKill;
    }

    public List<Reward> getAll() {
        List<Reward> ret = Lists.newArrayList();
        ret.addAll(this.extraRewards);
        ret.addAll(this.normalReward);
        ret.addAll(this.firstKillReward);
        ret.addAll(activityReward);
        return ret;
    }

}
