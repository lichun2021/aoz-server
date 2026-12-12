package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.bean.Reward;

import java.util.List;

public class CollectHeroPayConf extends PaymentConf {

    private int heroGid;
    private List<Reward> rewards;
    private int count;

    public CollectHeroPayConf(Row row, int idx) {
        super(row, idx);
        this.heroGid = row.getInt("heroId");
        this.rewards = ConfUtil.parseRewardStr(row.getString("rewards"));
        this.count = row.getInt("daily_cout");
    }

    public int getHeroGid() {
        return heroGid;
    }

    public List<Reward> getRewards() {
        return rewards;
    }

    public int getCount() {
        return count;
    }
}
