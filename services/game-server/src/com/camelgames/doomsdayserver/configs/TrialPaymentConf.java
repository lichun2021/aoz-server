package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.bean.Reward;

import java.util.List;

public class TrialPaymentConf extends PaymentConf {

    private int visible;
    private List<Reward> rewards;
    private int count;
    
    public TrialPaymentConf() {
        
    }

    public TrialPaymentConf(Row row, int index) {
        super(row, index);
        visible = row.getInt("visible");
        rewards = ConfUtil.parseRewardStr(row.getString("rewards"));
        count = row.getInt("cout");
    }

    public int getVisible() {
        return visible;
    }

    public List<Reward> getRewards() {
        return rewards;
    }

    public int getCount() {
        return count;
    }
}
