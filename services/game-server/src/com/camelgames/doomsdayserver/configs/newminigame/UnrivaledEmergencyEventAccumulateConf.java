package com.camelgames.doomsdayserver.configs.newminigame;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.google.common.collect.Lists;

import java.util.Collections;
import java.util.List;

public class UnrivaledEmergencyEventAccumulateConf {

    public int num;

    public List<Reward> rewards = Lists.newArrayList();

    public void init(Row row) {
        this.num = row.getInt("num");

        String rewardStr = row.getCellByName("reward").getString();
        if (!StringUtil.isNullOrTrimEmpty(rewardStr)) {
            ConfUtil.parseReward(rewardStr, rewards);
        }
        rewards = Collections.unmodifiableList(rewards);
    }

    public int getNum() {
        return num;
    }

    public List<Reward> getRewards() {
        return rewards;
    }
}
