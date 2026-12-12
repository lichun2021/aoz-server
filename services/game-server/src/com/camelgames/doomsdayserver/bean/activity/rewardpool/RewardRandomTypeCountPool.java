package com.camelgames.doomsdayserver.bean.activity.rewardpool;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.camelgames.doomsdayserver.bean.Reward;
/**
 * 随机产生奖励个数count，从reward中抽取count次奖励
 * 
 * ***/
public class RewardRandomTypeCountPool extends RewardRandomPool {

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
        List<Integer> rewardIndexs = new ArrayList<Integer>();
        if (count > 0) {
            for (int i = 0; i < count; i++) {
                int ran = random.nextInt(rewards.size());
                while (i < rewards.size() && rewardIndexs.contains(ran)) {
                    ran = random.nextInt(rewards.size());
                }
                rewardIndexs.add(ran);
            }
            for (Integer index : rewardIndexs) {
                Reward reward = rewards.get(index);
                resultRewards.add(new Reward(reward.getId(), reward.getLevel(), reward.getCount()));
            }
        }
        return resultRewards;
    }

}
