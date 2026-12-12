package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;

public class TitanActivePaymentConf extends PaymentConf {
    protected List<Reward> rewards;
    protected int wtype;
    
    public TitanActivePaymentConf(Row row, int index) {
        super(row, index);
        this.rewards = ConfUtil.parseRewardStr(row.getCellByName("rewards").getString());
        this.wtype = row.getCellByName("unlock").getInt();
    }
    
    public void setRewards(List<Reward> rewards) {
        this.rewards = rewards;
    }

    public List<Reward> getRewards() {
        return rewards;
    }
    
    public int getWType() {
        return wtype;
    }
}
