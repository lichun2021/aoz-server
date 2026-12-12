package com.camelgames.doomsdayserver.configs.survivalwar;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

/**
 * 地格争夺战-个人段位奖励-赛季结束时发邮件
 */
public class SurvivalWarUserRewardConf extends MessageBase {

    private List<Integer> ranks = Lists.newArrayList();
    private List<Reward> rewards;
    private List<Integer> serverOpenTimes = Lists.newArrayList();

    public SurvivalWarUserRewardConf() {

    }

    public void init(Row row) {
        this.ranks = GameUtility.convertStringToList(row.getCellByName("ind").getString(), Integer.class);
        this.rewards = ConfUtil.parseRewardStr(row.getString("reward"));
        this.serverOpenTimes = GameUtility.convertStringToList(row.getCellByName("OpenTime").getString(), Integer.class);
    }

    @MessageField(name = "min")
    public int getMinRank() {
        return ranks.get(0);
    }

    @MessageField(name = "max")
    public int getMaxRank() {
        return ranks.get(1);
    }
    
    @MessageField(name = "min_so")
    public int getMinServreOpenTime() {
        return serverOpenTimes.get(0);
    }

    @MessageField(name = "max_so")
    public int getMaxServerOpenTime() {
        return serverOpenTimes.get(1);
    }

    @MessageField(name = "r")
    public List<Reward> getRewards() {
        return rewards;
    }

}