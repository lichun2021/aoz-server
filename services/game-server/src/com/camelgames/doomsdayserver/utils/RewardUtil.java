package com.camelgames.doomsdayserver.utils;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.tools.MathUtils;
import com.google.common.base.Joiner;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;

public class RewardUtil {
    public static void combine(List<Reward> rewards, Reward addReward) {
        Reward sameReward = null;
        for (Reward r : rewards) {
            if (r.getId() == addReward.getId() && r.getLevel() == addReward.getLevel()) {
                sameReward = r;
                break;
            }
        }
        if (sameReward == null) {
            rewards.add(addReward);
        } else {
            rewards.remove(sameReward);
            rewards.add(new Reward(sameReward.getId(), sameReward.getLevel(), sameReward.getCount() + addReward.getCount()));
        }
    }

    public static List<Reward> combine(List<Reward> list) {
        List<Reward> result = Lists.newArrayList();
        for (Reward r : list)
            combine(result, r);
        return result;
    }

    public static List<Reward> combine(List<Reward> list1, List<Reward> list2) {
        List<Reward> rewards = Lists.newArrayList();

        for (Reward r : list1)
            combine(rewards, r);

        for (Reward r : list2)
            combine(rewards, r);

        return rewards;
    }

    public static List<Reward> multiRewards(List<Reward> rewards, float mult) {
        List<Reward> ret = Lists.newArrayList();
        if (rewards != null) {
            for (Reward reward : rewards)
                ret.add(new Reward(reward.getId(), reward.getLevel(), (int) Math.round(reward.getCount() * mult)));
        }
        return ret;
    }

    public static List<Reward> multiRewards(List<Reward> rewards, int mult) {
        List<Reward> ret = Lists.newArrayList();
        if (rewards != null) {
            for (Reward reward : rewards)
                ret.add(new Reward(reward.getId(), reward.getLevel(), reward.getCount() * mult));
        }
        return ret;
    }

    public static Reward multiReward(Reward r, int mult) {
        return new Reward(r.getId(), r.getLevel(), r.getCount() * mult);
    }

    public static List<Reward> parseRewardStrWithOriginalLevel(String rewardItemStr) {
        if (rewardItemStr == null) {
            return new ArrayList<Reward>();
        }
        List<Reward> retList = new ArrayList<Reward>();
        String[] rewardArr = rewardItemStr.split(";");
        for (String str : rewardArr) {
            String[] strArr = str.split(",");
            if (strArr.length != 3) {
                continue;
            }
            Integer rewardGid = MathUtils.parseInt(strArr[0]);
            int rewardLevel = MathUtils.parseInt(strArr[1]);
            Integer rewardCount = MathUtils.parseInt(strArr[2]);
            retList.add(new Reward(rewardGid, rewardLevel, rewardCount));
        }
        return retList;
    }

    public static String toSiconStr(List<Reward> rewards) {
        if (rewards == null) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        for (Reward reward : rewards) {
            sb.append(reward.getId());
            sb.append(",");
            sb.append(reward.getLevel());
            sb.append(",");
            sb.append(reward.getCount());
            sb.append(";");
        }
        return sb.toString();
    }

    public static String to(List<Reward> rewards) {
        if (rewards == null) {
            return null;
        }
        List<Integer> lists = Lists.newArrayList();
        for (Reward reward : rewards) {
            lists.add(reward.getId());
            lists.add(reward.getLevel());
            lists.add(reward.getCount());
        }
        return Joiner.on(',').join(lists);
    }

    public static List<Reward> from(String str) {
        List<Reward> rewards = Lists.newArrayList();
        if (!StringUtil.isNullOrTrimEmpty(str)) {
            List<String> ints = Splitter.on(',').splitToList(str);
            for (int i = 0; i < ints.size(); i = i + 3) {
                int id = Integer.parseInt(ints.get(i));
                int level = Integer.parseInt(ints.get(i + 1));
                int count = Integer.parseInt(ints.get(i + 2));
                rewards.add(new Reward(id, level, count));
            }
        }
        return rewards;
    }

    public static List<Integer> toList(List<Reward> rewardList) {
        List<Integer> list = Lists.newArrayList();
        for (Reward reward : rewardList) {
            list.add(reward.getId());
            list.add(reward.getLevel());
            list.add(reward.getCount());
        }
        return list;
    }

    public static List<Reward> fromList(List<Integer> ints) {
        List<Reward> rewards = Lists.newArrayList();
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
        List<Reward> newRewards = Lists.newArrayList();
        for (Reward reward : rewards) {
            add(newRewards, reward.getId(), reward.getLevel(), reward.getCount());
        }
        return newRewards;
    }

    public static String convertListToStr(List<Reward> rewards) {
        List<Integer> list = Lists.newArrayList();
        for (Reward reward : rewards) {
            list.add(reward.getId());
            list.add(reward.getLevel());
            list.add(reward.getCount());
        }
        return GameUtility.convertListToString(list);
    }

}
