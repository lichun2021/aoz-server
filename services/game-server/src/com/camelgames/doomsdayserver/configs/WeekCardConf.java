package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;


/**
 * @author ASUS
 *
 */
public class WeekCardConf extends PaymentConf {
    List<Reward> rewards;
    List<Reward> extraRewards;
    int gems;
    int cityLevel;
    int openTime;

    public WeekCardConf(Row row, int index) {
        super(row, index);
        this.rewards = ConfUtil.parseRewardStr(row.getCellByName("rewards").getString());
        this.gems = row.getCellByName("gems").getInt(0);
        this.cityLevel = ConfUtil.getDataLevel(row.getCellByName("cityLevel").getInt(0));
        this.extraRewards = ConfUtil.parseRewardStr(row.getCellByName("firstTimeRewards").getString());
        this.openTime = row.getCellByName("open_time").getInt(0);
    }

    public List<Reward> getRewards() {
        return rewards;
    }

    public int getGems() {
        return gems;
    }

    public int getCityLevel() {
        return cityLevel;
    }

    public List<Reward> getExtraRewards() {
        return extraRewards;
    }

    public int getOpenTime() {
        return openTime;
    }

}
