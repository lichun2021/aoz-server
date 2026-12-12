package com.camelgames.doomsdayserver.configs;

import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class AllianceDailyBossRankRewardConf extends MessageBase {
    int minRank;
    int maxRank;
    List<Reward> rewards;

    public void init(int minRank, int maxRank, String rewardStr) {
        this.minRank = minRank;
        this.maxRank = maxRank;
        rewards = Collections.unmodifiableList(ConfUtil.parseRewardStr(rewardStr));
    }

    @MessageField(name = "s_ind")
    public int getMinRank() {
        return minRank;
    }

    @MessageField(name = "e_ind")
    public int getMaxRank() {
        return maxRank;
    }

    @MessageField(name = "r")
    public List<Reward> getRewards() {
        return rewards;
    }

    public boolean inRank(int rank) {
        return rank >= minRank && rank <= maxRank;
    }
}
