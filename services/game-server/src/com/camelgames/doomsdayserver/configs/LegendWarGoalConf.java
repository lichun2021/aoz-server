package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.google.common.collect.Lists;

public class LegendWarGoalConf {

    private int minLevel;
    private int maxLevel;
    private long goal;
    private List<Reward> resources = Lists.newArrayList();
    private List<Reward> legendResources = Lists.newArrayList();

    public LegendWarGoalConf() {

    }

    public void init(Row row) {
        this.minLevel = ConfUtil.getDataLevel(row.getCellByName("min").getInt());
        this.maxLevel = ConfUtil.getDataLevel(row.getCellByName("max").getInt());
        this.goal = row.getCellByName("goal").getLong();

        String rewardStr = row.getCellByName("resources").getString();
        if (!StringUtil.isNullOrTrimEmpty(rewardStr)) {
            ConfUtil.parseReward(rewardStr, resources);
        }

        String legendResourcesStr = row.getCellByName("legendResources").getString();
        if (!StringUtil.isNullOrTrimEmpty(legendResourcesStr)) {
            ConfUtil.parseReward(legendResourcesStr, legendResources);
        }
    }

    public long getGoal() {
        return goal;
    }

    public List<Reward> getResources() {
        return resources;
    }

    public List<Reward> getLegendResources() {
        return legendResources;
    }

    public List<Reward> getClientRewards() {
        return RewardUtil.combine(this.resources, this.legendResources);
    }

    public int getMinLevel() {
        return minLevel;
    }

    public int getMaxLevel() {
        return maxLevel;
    }

}