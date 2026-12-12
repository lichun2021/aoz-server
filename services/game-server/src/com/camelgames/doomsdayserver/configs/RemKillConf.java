package com.camelgames.doomsdayserver.configs;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Random;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.messages.MessageBase;
import com.camelgames.tools.RandomElementFactory;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class RemKillConf extends MessageBase {

    int gid;
    int levelMin;
    int levelMax;
    List<Integer> soldiersPool = Lists.newArrayList();
    int soldiersCount;
    float captiveProbability;
    float captiveRate;
    List<Reward> reward1 = Lists.newArrayList();
    RandomElementFactory<Reward> reward1Fac = new RandomElementFactory<Reward>();
    RandomElementFactory<Integer> rewardCount1Fac = new RandomElementFactory<Integer>();
    List<Reward> reward2 = Lists.newArrayList();
    RandomElementFactory<Reward> reward2Fac = new RandomElementFactory<Reward>();
    RandomElementFactory<Integer> rewardCount2Fac = new RandomElementFactory<Integer>();
    int exp;

    public RemKillConf() {

    }

    public void init(Row row) {
        gid = row.getCellByName("id").getInt();
        levelMin = ConfUtil.getDataLevel(row.getCellByName("levelMin").getInt());
        levelMax = ConfUtil.getDataLevel(row.getCellByName("levelMax").getInt());
        soldiersPool = GameUtility.convertStringToList(row.getCellByName("soldiersPool").getString().replaceAll(";", ","), Integer.class);
        soldiersCount = row.getCellByName("soldiersCount").getInt();
        captiveProbability = row.getCellByName("captiveProbability").getFloat();
        captiveRate = row.getCellByName("captiveRate").getFloat();
        parseReward(row, "reward1", reward1, reward1Fac);
        parseCount(row, "rewardCount1", rewardCount1Fac);
        parseReward(row, "reward2", reward2, reward2Fac);
        parseCount(row, "rewardCount2", rewardCount2Fac);
        exp = row.getCellByName("exp").getInt(0);
    }

    private void parseReward(Row row, String cellName, List<Reward> reward, RandomElementFactory<Reward> rewardFactory) {
        List<Integer> list = GameUtility.convertStringToList(row.getCellByName(cellName).getString().replaceAll(";", ","), Integer.class);
        for (int index = 0; index < list.size(); index += 4) {
            int gid = list.get(index);
            int level = ConfUtil.getDataLevel(list.get(index + 1));
            int count = list.get(index + 2);
            int prob = list.get(index + 3);

            reward.add(new Reward(gid, level, count));
            rewardFactory.add(new Reward(gid, level, count), prob);
        }
    }

    private void parseCount(Row row, String cellName, RandomElementFactory<Integer> rewardCountFactory) {
        List<Integer> list = GameUtility.convertStringToList(row.getCellByName(cellName).getString().replaceAll(";", ",").replaceAll("-", ","), Integer.class);
        for (int index = 0; index < list.size(); index += 2) {
            int count = list.get(index);
            int prob = list.get(index + 1);

            rewardCountFactory.add(count, prob);
        }
    }

    public int getGid() {
        return gid;
    }

    public int getLevelMin() {
        return levelMin;
    }

    public int getLevelMax() {
        return levelMax;
    }

    public List<Integer> getSoldiersPool() {
        return soldiersPool;
    }

    public int getSoldiersCount() {
        return soldiersCount;
    }

    public float getCaptiveProbability() {
        return captiveProbability;
    }

    public float getCaptiveRate() {
        return captiveRate;
    }

    public List<Reward> getReward1() {
        return reward1;
    }

    public RandomElementFactory<Reward> getReward1Fac() {
        return reward1Fac;
    }

    public RandomElementFactory<Integer> getRewardCount1Fac() {
        return rewardCount1Fac;
    }

    public List<Reward> getReward2() {
        return reward2;
    }

    public RandomElementFactory<Reward> getReward2Fac() {
        return reward2Fac;
    }

    public RandomElementFactory<Integer> getRewardCount2Fac() {
        return rewardCount2Fac;
    }

    public Map<Integer, Integer> randomSoliders() {
        int interval = 100;
        Map<Integer, Integer> soliders = Maps.newHashMap();

        RandomElementFactory<Integer> fac = new RandomElementFactory<Integer>();
        for (int gid : this.soldiersPool) {
            fac.add(gid, 10);
        }
        for (int i = 1; i <= soldiersCount / interval; i += 1) {
            int gid = fac.get();
            int newCount = interval;
            if (soliders.containsKey(gid)) {
                newCount += soliders.get(gid);
            }
            soliders.put(gid, newCount);
        }
        return soliders;
    }

    public List<Reward> getClientRewards() {
        return RewardUtil.combine(this.reward1, this.reward2);
    }

    public List<Reward> getWinReward() {
        List<Reward> rewards = Lists.newArrayList();
        int count1 = rewardCount1Fac.get();
        for (int i = 0; i < count1; i++) {
            rewards.add(reward1Fac.get());
        }

        int count2 = rewardCount2Fac.get();
        for (int i = 0; i < count2; i++) {
            rewards.add(reward2Fac.get());
        }
        return RewardUtil.combine(rewards);
    }

    private static Random random = new Random();
    public Map<Integer, Integer> captiveSoliders(Map<Integer, Integer> battleSoliders) {
        Map<Integer, Integer> map = Maps.newHashMap();
        float prob = random.nextFloat();
        if (prob <= captiveProbability) {
            for (Entry<Integer, Integer> ent : battleSoliders.entrySet()) {
                int newCount = (int) (ent.getValue() * captiveRate);
                if (newCount > 0) {
                    map.put(ent.getKey(), newCount);
                }
            }
        }
        return map;
    }

    public int getExp() {
        return exp;
    }

}
