package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.service.CityService;
import com.google.common.collect.Lists;

public class MonsterMinRewardConf {

    private int minLvl;
    private int maxLvl;
    private List<Reward> rewards = Lists.newArrayList();

    public void init(Row row) {
        this.minLvl = ConfUtil.getDataLevel(row.getCellByName("min_level").getInt());
        this.maxLvl = ConfUtil.getDataLevel(row.getCellByName("max_level").getInt());
        this.rewards = ConfUtil.parseRewardStr(row.getCellByName("rewards").getString());
    }

    public List<Reward> getReward() {
        return this.rewards;
    }

    public int getMinLvl() {
        return minLvl;
    }

    public int getMaxLvl() {
        return maxLvl;
    }

    public static List<Reward> getMinReward(long userId, List<MonsterMinRewardConf> confs) {
        int cityLevel = CityService.instance.getCityLevel(userId);
        for (MonsterMinRewardConf conf : confs) {
            if (conf.getMinLvl() <= cityLevel && cityLevel <= conf.getMaxLvl()) {
                return conf.getReward();
            }
        }
        return new ArrayList<Reward>();
    }

}
