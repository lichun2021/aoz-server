package com.camelgames.doomsdayserver.bean.activity.rewardpool;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.camelgames.doomsdayserver.bean.Reward;

/**
 * 随机产生reward的数量，返回reward*count
 * 
 * ***/
public class RewardRandomCountPool extends RewardRandomPool {
    public RewardRandomCountPool(boolean b) {
        super(b);
    }

    public RewardRandomCountPool() {
        super();
    }

    public List<Reward> getRandomReward() {
        Random random = new Random();
        int count = 0;
        int value = 0;
        int r = random.nextInt(maxValue);
        for (int i = 0; i < probs.size(); i++) {
            value = value + probs.get(i)[0];
            if (r <= value) {
                count = probs.get(i)[1];
                break;
            }
        }
        List<Reward> resultRewards = new ArrayList<Reward>();
        if (count > 0) {
            for (Reward reward : rewards) {
                resultRewards.add(new Reward(reward.getId(), reward.getLevel(), reward.getCount() * count));
            }
        }
        return resultRewards;
    }
}
