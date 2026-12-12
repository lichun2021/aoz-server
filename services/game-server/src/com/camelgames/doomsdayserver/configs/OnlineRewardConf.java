package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.messages.MessageBase;
import com.google.common.collect.Lists;

public class OnlineRewardConf extends MessageBase {

    private int id;
    private List<Reward> rewards = Lists.newArrayList();

    public void init(Row row) {
        this.id = row.getCellByName("times").getInt();
        String rewardStr = row.getCellByName("rewards").getString();
        if (!StringUtil.isNullOrTrimEmpty(rewardStr)) {
            ConfUtil.parseReward(rewardStr, rewards);
        }
    }

    public int getId() {
        return id;
    }

    public List<Reward> getRewards() {
        return rewards;
    }

}
