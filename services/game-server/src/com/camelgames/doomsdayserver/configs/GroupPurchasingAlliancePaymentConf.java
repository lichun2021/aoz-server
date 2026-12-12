package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.bean.Reward;
import com.google.common.collect.Lists;

import java.util.List;

public class GroupPurchasingAlliancePaymentConf extends PaymentConf {
    private List<Reward> rewards = Lists.newArrayList();
    private int stage;

    private String newItems;
    
    public GroupPurchasingAlliancePaymentConf(Row row, int index) {
        super(row, index);
        rewards = ConfUtil.parseRewardStr(row.getCellByName("rewards").getString());
        stage = row.getCellByName("alliancePrice_stage").getInt();
    }

    public List<Reward> getRewards() {
        return rewards;
    }

    public int getStage() {
        return stage;
    }

    public String getNewItems() {
        return newItems;
    }
}
