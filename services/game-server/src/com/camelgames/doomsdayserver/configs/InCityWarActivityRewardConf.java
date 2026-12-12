package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;

public class InCityWarActivityRewardConf {
    int minLevel;
    int maxLevel;
    Reward r;
    float[] f1;
    float[] f2;
    int scoreThreshold;

    public InCityWarActivityRewardConf(Row row) {
        List<Integer> rewardData = GameUtility.splitAsIntegerList(row.getString("reward"), ",");
        Assertion.isTrue(rewardData.size() == 2, "InCityWarActivityRewardConf reward error!reward=%s", row.getString("reward"));
        r = new Reward(rewardData.get(0), ConfUtil.getDataLevel(rewardData.get(1)), 1);
        f1 = parseFunctionParameter(row.getString("function1"));
        f2 = parseFunctionParameter(row.getString("function2"));
        minLevel = ConfUtil.getDataLevel(row.getInt("lv"));
        scoreThreshold = row.getInt("parameter");
    }

    private float[] parseFunctionParameter(String str) {
        List<Float> list = GameUtility.convertStringToList(str, Float.class);
        Assertion.isTrue(list.size() == 2, "InCityWarActivityRewardConf function error!str=%s", str);
        float[] f = new float[2];
        f[0] = list.get(0);
        f[1] = list.get(1);
        return f;
    }

    public Reward computeReward(int score) {
        float [] f = score <= scoreThreshold ? f1:f2;
        int c = (int) (Math.ceil(Math.pow(score, f[0]) * f[1]));
        return new Reward(r.getId(), r.getLevel(), c);
    }

    public Reward getDisplayReward() {
        return new Reward(r.getId(), r.getLevel(), 0);
    }

    public boolean levelValid(int level) {
        return level >= minLevel && level <= maxLevel;
    }

    public void setMaxLevel(int maxLevel) {
        this.maxLevel = maxLevel;
    }

    public int getMaxLevel() {
        return maxLevel;
    }

    public int getMinLevel() {
        return minLevel;
    }
}
