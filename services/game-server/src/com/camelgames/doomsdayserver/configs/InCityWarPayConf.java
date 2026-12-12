package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.bean.Reward;

import java.util.List;

public class InCityWarPayConf extends PaymentConf {

    private List<Reward> rewards;
    private String icon;
    private int dailyCount;

    public InCityWarPayConf() {

    }

    public InCityWarPayConf(Row row, int index) {
        super(row, index);
        rewards = ConfUtil.parseRewardStr(row.getString("rewards"));
        icon = row.getString("icon");
        dailyCount = row.getInt("daily_cout");
    }

    public List<Reward> getRewards() {
        return rewards;
    }

    public String getIcon() {
        return icon;
    }

    public int getDailyCount() {
        return dailyCount;
    }
}
