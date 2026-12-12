package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.bean.RandomReward;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.MathUtils;
import com.google.common.collect.Lists;

public class ActivityMonsterLevelRewardConf {
    private int level;
    List<Reward> randomRewards;
    private double[] probs;
    List<Integer> randomCount;
    private double[] randomCountProbs;

    List<Reward> killedRandomRewards;
    private double[] killProbs;
    List<Integer> killRewardCount;
    private double[] killRewardCountProbs;

    List<List<Reward>> fixedRewardsList;

    public static final int min_proportion = 10000;

    public ActivityMonsterLevelRewardConf(Row row) {
        this.level = ConfUtil.getDataLevel(row.getInt("level"));

        fixedRewardsList = Lists.newArrayList();
        fixedRewardsList.add(ConfUtil.parseRewardStr(row.getString("reward1")));
        for (int index = 2; index <= GlobalConf.instance.getActivityNpcIndexSize(); index++) {
            fixedRewardsList.add(ConfUtil.parseRewardStr(row.getString("reward1_" + index)));
        }

        this.randomRewards = new ArrayList<Reward>();
        this.probs = ConfUtil.parseProbRewardStr(row.getString("reward2"), this.randomRewards);
        this.randomCount = new ArrayList<Integer>();
        this.randomCountProbs = ConfUtil.parseCountRandomStr(row.getString("amount2"), this.randomCount);

        this.randomCount = Collections.unmodifiableList(this.randomCount);
        this.randomRewards = Collections.unmodifiableList(this.randomRewards);

        this.killedRandomRewards = new ArrayList<Reward>();
        this.killProbs = ConfUtil.parseProbRewardStr(row.getString("killreward1"), this.killedRandomRewards);
        this.killRewardCount = new ArrayList<Integer>();
        this.killRewardCountProbs = ConfUtil.parseCountRandomStr(row.getString("killreward2"), this.killRewardCount);

        this.killedRandomRewards = Collections.unmodifiableList(this.killedRandomRewards);
        this.killRewardCount = Collections.unmodifiableList(this.killRewardCount);
    }

    public int getLevel() {
        return level;
    }

    public List<Reward> getKilledRewards() {
        return getRandomRewardKilled().reward;
    }

    public RandomReward getRandomRewardKilled() {
        RandomReward randomReward = new RandomReward();
        int countIndex = MathUtils.getRandomIndexByRange(killRewardCountProbs);
        randomReward.randomCountIndex = Lists.newArrayList(countIndex);

        List<Reward> retList = new ArrayList<Reward>();
        int count = killRewardCount.get(countIndex);
        randomReward.randomRewardIndex = Lists.newArrayList();
        for (int i = 0; i < count; i++) {
            int rewardIndex = MathUtils.getRandomIndexByRange(killProbs);
            randomReward.randomRewardIndex.add(rewardIndex);
            Reward r = killedRandomRewards.get(rewardIndex);
            retList.add(r);
        }

        randomReward.reward = retList;
        return randomReward;

    }

    public RandomReward getRandomRewardByCount(int count, int npcIndex) {
        if (count <= 0) {
            return new RandomReward();
        }

        List<Reward> retList = new ArrayList<Reward>();
        List<Integer> randomCountList = new ArrayList<Integer>();
        List<Integer> rewardIndexList = new ArrayList<Integer>();
        for (int i = 0; i < count; i++) {
            int rewardCountIndex = MathUtils.getRandomIndexByRange(randomCountProbs);
            int rewardCount = randomCount.get(rewardCountIndex);
            int rewardIndex = MathUtils.getRandomIndexByRange(probs);
            Reward r = randomRewards.get(rewardIndex);
            randomCountList.add(rewardCount);
            rewardIndexList.add(rewardIndex);
            retList.add(new Reward(r.getId(), r.getLevel(), r.getCount() * rewardCount));
        }

        List<Reward> fixedRewards;
        if (npcIndex >= 0 && npcIndex < fixedRewardsList.size()) {
            fixedRewards = fixedRewardsList.get(npcIndex);
        } else {
            fixedRewards = fixedRewardsList.get(0);
            LoggerService.error("activity npc monster fix rewards conf error! npcIndex={}, fixedRewardsList size={}, level={}", npcIndex,
                    fixedRewardsList.size(), this.level);
        }
        for (Reward r : fixedRewards) {
            retList.add(new Reward(r.getId(), r.getLevel(), r.getCount() * count));
        }

        RandomReward randomReward = new RandomReward();
        randomReward.reward = retList;
        randomReward.randomCountIndex = randomCountList;
        randomReward.randomRewardIndex = rewardIndexList;
        return randomReward;
    }

    public List<Reward> getRewardByCount(int count, int npcIndex) {
        return getRandomRewardByCount(count, npcIndex).reward;
    }

}
