package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.bean.Reward;

import java.util.List;

public class AOZCoinExPaymentConf extends PaymentConf {
    int coin;
    String icon;
    int visibleMojo;
    List<Reward> rewards;
    int weekCount;

    public AOZCoinExPaymentConf() {

    }

    public AOZCoinExPaymentConf(Row row, int index) {
        super(row, index);
        this.coin = row.getCellByName("coin").getInt();
        this.icon = row.getCellByName("icon").getString();
        this.visibleMojo = row.getCellByName("visible").getInt(0);
        this.rewards = ConfUtil.parseRewardStr(row.getString("rewards"));
        this.weekCount = row.getInt("week_cout");
    }

    public int getCoin() {
        return coin;
    }

    public String getIcon() {
        return icon;
    }

    public int getVisibleMojo() {
        return visibleMojo;
    }

    public List<Reward> getRewards() {
        return rewards;
    }

    public int getWeekCount() {
        return weekCount;
    }
}
