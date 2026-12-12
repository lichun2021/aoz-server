package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.bean.Reward;
import com.google.common.collect.Lists;
import org.apache.commons.lang.StringUtils;

import java.util.List;

public class FifthAnniversaryGiveFlowerPayConf extends PaymentConf {

    private int flower;
    private List<Reward> specialRewards = Lists.newArrayList();
    private String icon;
    private int dailyCount;

    public FifthAnniversaryGiveFlowerPayConf(Row row, int index) {
        super(row, index);
        this.flower = row.getInt("flower");
        String rewardStr = row.getCellByName("reward").getString();
        if (StringUtils.isNotEmpty(rewardStr)) {
            specialRewards = ConfUtil.parseRewardStr(rewardStr);
        }
        this.icon = row.getString("icon");
        this.dailyCount = row.getInt("daily_cout");
    }

    public List<Reward> getRewards() {
        return Lists.newArrayList(new Reward(GlobalType.fifthAnniversaryFlower.id(), 0, flower));
    }

    public List<Reward> getSpecialRewards() {
        return specialRewards;
    }

    public int getFlower() {
        return flower;
    }

    public String getIcon() {
        return icon;
    }

    public int getDailyCount() {
        return dailyCount;
    }
}
