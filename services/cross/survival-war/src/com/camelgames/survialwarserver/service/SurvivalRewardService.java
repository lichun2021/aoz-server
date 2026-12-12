package com.camelgames.survialwarserver.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map.Entry;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.rpc.RPCErrorType;

public class SurvivalRewardService {

    public static SurvivalRewardService instance = new SurvivalRewardService();

    public void giveReward(long userId, List<Reward> rewards) {
        for (Reward reward : rewards) {
            giveReward(userId, reward.getId(), reward.getLevel(), reward.getCount());
        }
    }

    public void giveReward(long userId, int gid, int level, int count) {
        Assertion.isTrue(count >= 0, RPCErrorType.ErrorDataError, "user %d cost item error", userId);
        deltaReward(userId, gid, level, count);
    }

    public void payReward(long userId, List<Reward> rewards) {
        for (Reward reward : rewards) {
            payReward(userId, reward.getId(), reward.getLevel(), reward.getCount());
        }
    }

    public void payReward(long userId, int gid, int level, int count) {
        Assertion.isTrue(count >= 0, RPCErrorType.ErrorDataError, "user %d cost item error", userId);
        deltaReward(userId, gid, level, -count);
    }

    private void deltaReward(long userId, int gid, int level, int count) {
        if (count == 0)
            return;
        if (gid == GlobalType.survivalCoupons.id()) {
            SurvivalWarFlagService.instance.changeCoupons(userId, count);
        } else if(gid == GlobalType.survivalScore.id()) {
            SurvivalWarFlagService.instance.changeScore(userId, count);
        }
    }

    public int getMojoByTime(int timeInSecond) {
        LinkedHashMap<Integer, Double> table = new LinkedHashMap<Integer, Double>();
        int minites = (int) Math.ceil(timeInSecond / 60.0);
        table.put(1440, 1.2);
        table.put(480, 1.3);
        table.put(120, 1.4);
        table.put(60, 1.6);
        table.put(30, 2.0);
        table.put(0, 3.0);
        double mojo = 0;
        for (Entry<Integer, Double> item : table.entrySet()) {
            if (minites > item.getKey()) {
                mojo += (minites - item.getKey()) * item.getValue();
                minites = item.getKey();
            }
        }
        return (int) Math.ceil(mojo);
    }

}
