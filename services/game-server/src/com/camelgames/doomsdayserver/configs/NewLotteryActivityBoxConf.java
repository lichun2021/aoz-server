package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;

import java.util.List;

public class NewLotteryActivityBoxConf extends MessageBase {
    private int times;
    private List<Reward> rewards;
    private boolean isNew;
    
    public NewLotteryActivityBoxConf() {}
    
    public NewLotteryActivityBoxConf(Row row) {
        times = row.getCellByName("times").getInt();
        rewards = ConfUtil.parseRewardStr(row.getCellByName("rewards").getString());
        isNew = row.getInt("new", 0) == 1;
    }

    public int getTimes() {
        return times;
    }

    public List<Reward> getRewards() {
        return rewards;
    }

    public boolean isNew() {
        return isNew;
    }
}
