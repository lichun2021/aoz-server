package com.camelgames.doomsdayserver.configs;

import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class InCityWarActivityRankConf extends MessageBase {
    int minRank;
    int maxRank;
    List<Reward> rewards;
    public InCityWarActivityRankConf() {
    }

    public InCityWarActivityRankConf(Row row) {
        Integer[] rankRange = GameUtility.splitAsIntegerArray(row.getCellByName("ind").getString(), ",");
        minRank = rankRange[0];
        maxRank = rankRange[1];
        rewards = ConfUtil.parseRewardStr(row.getCellByName("reward").getString());
        rewards = Collections.unmodifiableList(rewards);
    }

    @MessageField(name = "s_ind", comments = "开始排名")
    public int getMinRank() {
        return minRank;
    }

    @MessageField(name = "e_ind", comments = "结束排名")
    public int getMaxRank() {
        return maxRank;
    }

    @MessageField(name = "r", comments = "奖励")
    public List<Reward> getRewards() {
        return rewards;
    }

    public boolean inRank(int rank) {
        return rank >= minRank && rank <= maxRank;
    }
}
