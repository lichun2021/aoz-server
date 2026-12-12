package com.camelgames.slg.gmtools.configs;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.slg.gmtools.bean.Reward;
import com.camelgames.superkingserver.GameUtility;
import com.camelgames.superkingserver.utils.StringUtil;

public class RewardUtils {
    public static List<Reward> from(String str) {
        List<Reward> rewards = new ArrayList<Reward>();
        if (!StringUtil.isNullOrTrimEmpty(str)) {
            String[] ints = str.split(",");
            for (int i = 0; i < ints.length; i = i + 3) {
                int id = Integer.parseInt(ints[i]);
                int level = Integer.parseInt(ints[i + 1]);
                int count = Integer.parseInt(ints[i + 2]);
                rewards.add(new Reward(id, level, count));
            }
        }
        return rewards;
    }

    public static List<Integer> toList(List<Reward> rewardList) {
        List<Integer> list = new ArrayList<Integer>();
        for (Reward reward : rewardList) {
            list.add(reward.getId());
            list.add(reward.getLevel());
            list.add(reward.getCount());
        }
        return list;
    }

    public static List<Reward> fromList(List<Integer> ints) {
        List<Reward> rewards = new ArrayList<Reward>();
        if (ints != null) {
            for (int i = 0; i < ints.size(); i = i + 3) {
                int id = ints.get(i);
                int level = ints.get(i + 1);
                int count = ints.get(i + 2);
                rewards.add(new Reward(id, level, count));
            }
        }
        return rewards;
    }

    public static void add(List<Reward> rewards, int type, int level, int count) {
        for (int i = 0; i < rewards.size(); i++) {
            Reward reward = rewards.get(i);

            if (reward.getId() == type && reward.getLevel() == level) {
                reward = new Reward(type, level, count + reward.getCount());
                rewards.set(i, reward);
                return;
            }
        }
        rewards.add(new Reward(type, level, count));
    }

    public static List<Reward> combineById(List<Reward> rewards) {
        List<Reward> newRewards = new ArrayList<Reward>();
        for (Reward reward : rewards) {
            add(newRewards, reward.getId(), reward.getLevel(), reward.getCount());
        }
        return newRewards;
    }

    public static String convertListToStr(List<Reward> rewards) {
        List<Integer> list = new ArrayList<Integer>();
        for (Reward reward : rewards) {
            list.add(reward.getId());
            list.add(reward.getLevel());
            list.add(reward.getCount());
        }
        return GameUtility.convertListToString(list);
    }

}
