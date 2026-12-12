package com.camelgames.doomsdayserver.configs;

import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.tools.MathUtils;

public class AllianceBossUserRankRewardConf extends MessageBase {
    private int rank;
    private int endRank;
    private List<Reward> rewards;

    public void init(Row row) {
        String[] s = row.getString("ind").split(",");
        rank = MathUtils.parseInt(s[0]);
        endRank = MathUtils.parseInt(s[1]);
        rewards = Collections.unmodifiableList(ConfUtil.parseRewardStr(row.getString("reward")));
    }

    @MessageField(name = "rk")
    public int getRank() {
        return rank;
    }

    @MessageField(name = "e_rk")
    public int getEndRank() {
        return endRank;
    }

    @MessageField(name = "rs")
    public List<Reward> getRewards() {
        return rewards;
    }

}
