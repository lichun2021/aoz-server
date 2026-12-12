package com.camelgames.doomsdayserver.bean.activity.rewardpool;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;

public abstract class RewardRandomPool {
    public int maxValue = 10000;
    private boolean dynamicMaxValue = false;
    public List<Reward> rewards;
    public List<int[]> probs;

    public RewardRandomPool() {
        this(false);
    }

    public RewardRandomPool(boolean dynamicMaxValue) {
        this.dynamicMaxValue = dynamicMaxValue;
    }

    public abstract List<Reward> getRandomReward();

    public void setRewardProbability(String rewardStr, String probStr) {
        List<Reward> rewards = ConfUtil.parseRewardStr(rewardStr);
        String[] rewardArr = probStr.split(";");
        List<int[]> probs = new ArrayList<int[]>();
        int totalValue = 0;
        for (String str : rewardArr) {
            String[] strArr = str.split(",");
            int rv = Integer.parseInt(strArr[1].trim());
            totalValue += rv;
            probs.add(new int[] { rv, Integer.parseInt(strArr[0].trim()) });
        }
        if (dynamicMaxValue) {
            maxValue = totalValue;
        }
        this.probs = probs;
        this.rewards = rewards;
    }

    public List<Reward> getRewards() {
        return rewards;
    }

    public List<int[]> getProbs() {
        return probs;
    }

}
