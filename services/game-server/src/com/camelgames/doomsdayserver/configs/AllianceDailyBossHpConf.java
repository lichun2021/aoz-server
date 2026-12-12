package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class AllianceDailyBossHpConf extends MessageBase {
    double hpPercent;
    List<AllianceDailyBossRankRewardConf> rankRewards;

    private static int[] startRank = new int[] { 1, 2, 3, 4, 11, 21, 51 };
    private static int[] endRank = new int[] { 1, 2, 3, 10, 20, 50, 999 };

    public void init(Row row) {
        hpPercent = row.getCellByName("hp").getDouble() / 100f;
        rankRewards = Lists.newArrayList();
        for (int index = 0; index < startRank.length; index++) {
            AllianceDailyBossRankRewardConf conf = new AllianceDailyBossRankRewardConf();
            conf.init(startRank[index], endRank[index], row.getCellByName("reward" + (index + 1)).getString());
            rankRewards.add(conf);
        }
    }

    @MessageField(name = "hp")
    public double getHpPercent() {
        return hpPercent;
    }

    @MessageField(name = "r")
    public List<AllianceDailyBossRankRewardConf> getRankRewards() {
        return rankRewards;
    }
}
