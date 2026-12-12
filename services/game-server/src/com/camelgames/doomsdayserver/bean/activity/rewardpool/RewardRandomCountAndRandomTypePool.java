package com.camelgames.doomsdayserver.bean.activity.rewardpool;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.service.LoggerService;

public class RewardRandomCountAndRandomTypePool extends RewardRandomPool {
    public List<int[]> countProbs;

    public void setRewardProbability(String rewardStr, String probStr) {
        String[] rewardArr = rewardStr.split(";");
        rewards = new ArrayList<Reward>();
        // 存储奖励的概率，对应奖励的index
        probs = new ArrayList<int[]>();
        for (int i = 0; i < rewardArr.length; i++) {
            String[] arr = rewardArr[i].split(",");
            rewards.add(new Reward(Integer.parseInt(arr[0]), ConfUtil.getDataLevel(Integer.parseInt(arr[1])), Integer.parseInt(arr[2])));
            if(arr.length>3){
                probs.add(new int[] { Integer.parseInt(arr[3]), i });
            }else{
                probs.add(new int[] { i == rewardArr.length - 1 ? (this.maxValue / rewardArr.length + this.maxValue % rewardArr.length) : (this.maxValue / rewardArr.length), i });
            }
           
        }
        countProbs = new ArrayList<int[]>();
        for (String str : probStr.split(";")) {
            String[] strArr = str.split(",");
            int rv = Integer.parseInt(strArr[1].trim());
            countProbs.add(new int[] { rv, Integer.parseInt(strArr[0].trim()) });
        }

    }

    public List<Reward> getRandomReward() {
        // 先随机个数，再随机奖励
        Random random = new Random();
        int count = 0;
        int value = 0;
        int r = random.nextInt(maxValue);
        for (int i = 0; i < countProbs.size(); i++) {
            value = value + countProbs.get(i)[0];
            if (r <= value) {
                count = countProbs.get(i)[1];
                break;
            }            
        }
        
        List<Reward> resultRewards = new ArrayList<Reward>();
        value = 0;
        for (int i = 0; i < count; i++) {
            int rewardIndex = -1;
            r = random.nextInt(maxValue);
            for (int j = 0; j < probs.size(); j++) {
                value = value + probs.get(j)[0];
                if (r <= value) {
                    rewardIndex = probs.get(j)[1];
                    break;
                }
            }

            if (rewardIndex >= 0 && rewardIndex < rewards.size()) {
                resultRewards.add(new Reward(rewards.get(rewardIndex).getId(), rewards.get(rewardIndex).getLevel(), rewards.get(rewardIndex).getCount()));
            } else {
                LoggerService.error("RewardRandomCountAndRandomTypePool get reward index error reward size={} index={} count={}", rewards.size(), rewardIndex, count);
            }
        }
        return resultRewards;
    }

    public List<int[]> getCountProbs() {
        return countProbs;
    }

}
