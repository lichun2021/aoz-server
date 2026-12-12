package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.google.common.collect.Lists;

import java.util.Collections;
import java.util.List;

public class TowerDefenceEndlessRewardConf extends MessageBase {
    int wave;
    List<Reward> rewardList;
    List<Integer> probList;
    int minTower;

    public TowerDefenceEndlessRewardConf() {

    }

    public TowerDefenceEndlessRewardConf(Row row) {
        this.wave = row.getInt("wave");
        List<Integer> rewardData = GameUtility.convertStringToList(row.getCellByName("loot").getString().replaceAll(";", ","), Integer.class);
        rewardList = Lists.newArrayList();
        probList = Lists.newArrayList();
        for (int i = 0; i < rewardData.size(); i += 4) {
            int gid = rewardData.get(i);
            int level = ConfUtil.getDataLevel(rewardData.get(i + 1));
            int count = rewardData.get(i + 2);
            int prob = rewardData.get(i + 3);
            rewardList.add(new Reward(gid, level, count));
            probList.add(prob);
        }
        rewardList = Collections.unmodifiableList(rewardList);
        probList = Collections.unmodifiableList(probList);
        minTower = row.getInt("minTower");
    }

    public int getWave() {
        return wave;
    }

    public int getCount() {
        return rewardList.size();
    }

    public Reward getReward(int index) {
        return rewardList.get(index);
    }

    public int getProb(int index) {
        return probList.get(index);
    }

    public int getMinTower() {
        return minTower;
    }
}
