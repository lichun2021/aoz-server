package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewActivityRankRewards;
import com.camelgames.messages.MessageBase;
import com.google.common.collect.Lists;

public class AllianceDailyBigBossRankConf extends MessageBase {

    int min;
    int max;
    List<Reward> reward = Lists.newArrayList();

    public void init(Row row) {
        min = row.getCellByName("min").getInt();
        max = row.getCellByName("max").getInt();
        reward = ConfUtil.parseRewardStr(row.getCellByName("reward").getString());
    }

    public int getMin() {
        return min;
    }

    public int getMax() {
        return max;
    }

    public List<Reward> getReward() {
        return reward;
    }

    public ViewActivityRankRewards toView() {
        ViewActivityRankRewards view = new ViewActivityRankRewards();
        view.startRank = min;
        view.endRank = max;
        view.rewards = reward;
        return view;
    }

}
