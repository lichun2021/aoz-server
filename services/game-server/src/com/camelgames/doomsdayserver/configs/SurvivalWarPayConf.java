package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.bean.Reward;
import com.google.common.collect.Lists;
import org.apache.commons.lang.StringUtils;

import java.util.Collections;
import java.util.List;

public class SurvivalWarPayConf extends PaymentConf {
    private final int coin;
    private List<Reward> rewards = Lists.newArrayList();
    private final String icon;
    private final int order;
    private final int dailyCount;

    public SurvivalWarPayConf(Row row, int index) {
        super(row, index);
        coin = row.getCellByName("coin").getInt();
        String rewardStr = row.getCellByName("rewards").getString();
        if (StringUtils.isNotEmpty(rewardStr)) {
            rewards = ConfUtil.parseRewardStr(rewardStr);
        }
        icon = row.getCellByName("icon").getString();
        order = row.getCellByName("order").getInt();
        dailyCount = row.getCellByName("daily_count").getInt();
    }

    public int getCoin() {
        return coin;
    }

    public List<Reward> getRewards() {
        return Collections.unmodifiableList(rewards);
    }

    public String getIcon() {
        return icon;
    }

    public int getOrder() {
        return order;
    }

    public int getDailyCount() {
        return dailyCount;
    }
}