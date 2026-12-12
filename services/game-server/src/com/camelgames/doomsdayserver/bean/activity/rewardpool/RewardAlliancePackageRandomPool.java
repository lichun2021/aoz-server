package com.camelgames.doomsdayserver.bean.activity.rewardpool;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.service.LoggerService;

/**
 * 先根据probs随机选出奖励，再根据countProbs随机抽几次 Reward1 *
 * 67240036,1,3,1800;67240050,1,3,1800;随机奖励 Count1 1,5000；0,5000 随机个数
 * 
 * **/
public class RewardAlliancePackageRandomPool extends RewardRandomPool {

    public List<int[]> countProbs;

    @Override
    public void setRewardProbability(String rewardStr, String probStr) {
        String[] rewardArr = rewardStr.split(";");
        rewards = new ArrayList<Reward>();
        // 存储奖励的概率，对应奖励的index
        probs = new ArrayList<int[]>();
        for (int i = 0; i < rewardArr.length; i++) {
            String[] arr = rewardArr[i].split(",");
            rewards.add(new Reward(Integer.parseInt(arr[0]), ConfUtil.getDataLevel(Integer.parseInt(arr[1])), Integer.parseInt(arr[2])));
            if (arr.length == 3) {
                probs.add(new int[] { 10000, i });
            } else {
                probs.add(new int[] { Integer.parseInt(arr[3]), i });
            }
        }
        countProbs = new ArrayList<int[]>();
        for (String str : probStr.split(";")) {
            String[] strArr = str.split(",");
            int rv = Integer.parseInt(strArr[1].trim());
            if (strArr.length == 1) {
                countProbs.add(new int[] { 10000, Integer.parseInt(strArr[0].trim()) });
            } else {
                countProbs.add(new int[] { rv, Integer.parseInt(strArr[0].trim()) });
            }
        }
    }

    @Override
    public List<Reward> getRandomReward() {
        Random random = new Random();
        // 计算抽几次
        int count = 0;
        int value = 0;
        int max = 0;
        for (int i = 0; i < countProbs.size(); i++) {
            max += countProbs.get(i)[0];
        }
        int r = random.nextInt(max);
        for (int i = 0; i < countProbs.size(); i++) {
            value = value + countProbs.get(i)[0];
            if (r <= value) {
                count = countProbs.get(i)[1];
                break;
            }
        }

        List<Reward> resultRewards = new ArrayList<Reward>();
        List<Integer> addedIndex = new ArrayList<Integer>();
        for (int c = 0; c < count; c++) {
            int rewardIndex = -1;
            value = 0;

            max = 0;
            List<int[]> currentProbs = new ArrayList<int[]>();
            for (int i = 0; i < probs.size(); i++) {
                if (!addedIndex.contains(probs.get(i)[1])) {
                    max += probs.get(i)[0];
                    currentProbs.add(probs.get(i));
                }
            }

            r = random.nextInt(max);
            for (int i = 0; i < currentProbs.size(); i++) {
                value = value + currentProbs.get(i)[0];
                if (r <= value) {
                    rewardIndex = currentProbs.get(i)[1];
                    break;
                }
            }

            if (rewardIndex >= 0 && rewardIndex < rewards.size()) {
                resultRewards.add(new Reward(rewards.get(rewardIndex).getId(), rewards.get(rewardIndex).getLevel(), rewards.get(rewardIndex).getCount()));
                addedIndex.add(rewardIndex);
            } else {
                LoggerService.error("RewardAlliancePackageRandomPool get reward index error reward size={} index={} count={}", rewards.size(), rewardIndex, count);
            }
        }
        return resultRewards;
    }

    public List<int[]> getCountProbs() {
        return countProbs;
    }

}
