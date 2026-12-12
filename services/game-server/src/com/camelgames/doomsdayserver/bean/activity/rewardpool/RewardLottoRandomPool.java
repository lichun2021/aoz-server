package com.camelgames.doomsdayserver.bean.activity.rewardpool;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.service.LoggerService;

/**
 * 先根据probs随机选出奖励，再根据countProbs随机个数 Reward1 67240036,1,3,1800;67240050,1,3,1800;
 * 随机奖励 Count1 1,5000；0,5000 随机个数
 * 
 * **/
public class RewardLottoRandomPool extends RewardRandomPool {

    public List<int[]> countProbs;

    public RewardLottoRandomPool(boolean b) {
        super(b);
    }

    public RewardLottoRandomPool() {
        super();
    }

    public void setRewardProbability(String rewardStr, String probStr) {
        String[] rewardArr = rewardStr.split(";");
        rewards = new ArrayList<Reward>();
        // 存储奖励的概率，对应奖励的index
        probs = new ArrayList<int[]>();
        for (int i = 0; i < rewardArr.length; i++) {
            String[] arr = rewardArr[i].split(",");
            rewards.add(new Reward(Integer.parseInt(arr[0]), ConfUtil.getDataLevel(Integer.parseInt(arr[1])), Integer.parseInt(arr[2])));
            probs.add(new int[] { Integer.parseInt(arr[3]), i });
        }
        countProbs = new ArrayList<int[]>();
        for (String str : probStr.split(";")) {
            String[] strArr = str.split(",");
            int rv = Integer.parseInt(strArr[1].trim());
            countProbs.add(new int[] { rv, Integer.parseInt(strArr[0].trim()) });
        }

    }

    public List<Reward> getRandomReward() {
        Random random = new Random();
        int rewardIndex = -1;
        int value = 0;
        int r = random.nextInt(maxValue);
        for (int i = 0; i < probs.size(); i++) {
            value = value + probs.get(i)[0];
            if (r <= value) {
                rewardIndex = probs.get(i)[1];
                break;
            }
        }

        // 计算个数
        int count = 0;
        value = 0;
        r = random.nextInt(maxValue);
        for (int i = 0; i < countProbs.size(); i++) {
            value = value + countProbs.get(i)[0];
            if (r <= value) {
                count = countProbs.get(i)[1];
                break;
            }
        }
        List<Reward> resultRewards = new ArrayList<Reward>();
        if (count > 0) {
            if (rewardIndex >= 0 && rewardIndex < rewards.size()) {
                resultRewards.add(new Reward(rewards.get(rewardIndex).getId(), rewards.get(rewardIndex).getLevel(), rewards.get(rewardIndex).getCount() * count));
            } else {
                LoggerService.error("RewardLottoRandomPool get reward index error reward size={} index={} count={}", rewards.size(), rewardIndex, count);
                LoggerService.error("RewardLottoRandomPool index error!", new RuntimeException());
            }
        }
        return resultRewards;
    }

    public List<int[]> getCountProbs() {
        return countProbs;
    }

}
