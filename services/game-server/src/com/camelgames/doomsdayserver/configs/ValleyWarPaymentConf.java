package com.camelgames.doomsdayserver.configs;

import java.util.Collections;
import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ValleyWarPaymentConf extends PaymentConf {
    private int coin;
    private List<Reward> rewards = Lists.newArrayList();
    private int dailyCount;
    private String icon;
    private int order;
    
    public ValleyWarPaymentConf(Row row, int index) {
        super(row, index);
        coin = row.getCellByName("coin").getInt();
        String rewardStr = row.getCellByName("rewards").getString();
        if (StringUtils.isNotEmpty(rewardStr)) {
            rewards = ConfUtil.parseRewardStr(rewardStr);
        }
        dailyCount = row.getCellByName("daily_cout").getInt();
        icon = row.getCellByName("icon").getString();
        order = row.getCellByName("order").getInt();
    }

    public int getCoin() {
        return coin;
    }

    public List<Reward> getRewards() {
        return Collections.unmodifiableList(rewards);
    }

    public int getDailyCount() {
        return dailyCount;
    }

    public String getIcon() {
        return icon;
    }
    
    public int getOrder() {
        return order;
    }
}
