package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.bean.Reward;
import com.google.common.collect.Lists;
import org.apache.commons.lang.StringUtils;

import java.util.List;

public class SignBattlePassPayConf extends PaymentConf {

    private List<Reward> rewards = Lists.newArrayList();
    private int dailyCount;

    public SignBattlePassPayConf(Row row, int index) {
        super(row, index);
        String rewardStr = row.getCellByName("rewards").getString();
        if (StringUtils.isNotEmpty(rewardStr)) {
            rewards = ConfUtil.parseRewardStr(rewardStr);
        }
        this.dailyCount = row.getInt("daily_cout");
    }

    public List<Reward> getRewards() {
        return rewards;
    }

    public int getDailyCount() {
        return dailyCount;
    }

}
