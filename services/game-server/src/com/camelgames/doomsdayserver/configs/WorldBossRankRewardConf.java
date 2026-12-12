package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class WorldBossRankRewardConf extends MessageBase {
    int minRank;
    int maxRank;
    List<Reward> rewards;
    List<Reward> iconBoxRewards;

    public void init(Row row) {
        Integer[] rankRange = GameUtility.splitAsIntegerArray(row.getCellByName("ind").getString(), ",");
        minRank = rankRange[0];
        maxRank = rankRange[1];
        rewards = ConfUtil.parseRewardStr(row.getCellByName("reward").getString());
        iconBoxRewards = ConfUtil.parseRewardStr(row.getCellByName("reward1").getString());
        if (iconBoxRewards != null && iconBoxRewards.size() > 0) {
            //            Assertion.isTrue(iconBoxRewards.size() == 1, "world boss rank reward conf error! icon box rewards size must =1!");
            //            Assertion.isTrue(iconBoxRewards.get(0).getId() == GlobalType.itemIconBoxEffect1.getId(), "only support item IconBox effect1!");
        }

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

    @MessageField(name = "i_r")
    public List<Reward> getIconBoxRewards() {
        return iconBoxRewards;
    }

    public boolean inRank(int rank) {
        return rank >= minRank && rank <= maxRank;
    }
}
