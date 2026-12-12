package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.google.common.collect.Lists;

public class TkHuntTreasurePaymentConf extends PaymentConf {
    private List<Reward> rewards = Lists.newArrayList();

    public TkHuntTreasurePaymentConf(Row row, int i) {
        super(row, i);
        rewards = ConfUtil.parseRewardStr(row.getCellByName("rewards").getString());
    }
    
    public List<Reward> getRewards() {
        return rewards;
    }

}
