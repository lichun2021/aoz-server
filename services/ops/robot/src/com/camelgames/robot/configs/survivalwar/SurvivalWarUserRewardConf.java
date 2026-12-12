package com.camelgames.robot.configs.survivalwar;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.robot.configs.Row;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

/**
 * 地格争夺战-个人段位奖励-赛季结束时发邮件
 */
public class SurvivalWarUserRewardConf extends MessageBase {

    private List<Integer> ranks = Lists.newArrayList();
    private List<Reward> rewards;

    public SurvivalWarUserRewardConf() {

    }

    public void init(Row row) {
        this.ranks = GameUtility.convertStringToList(row.getCellByName("ind").getString(), Integer.class);
        this.rewards = ConfUtil.parseRewardStr(row.getString("reward"));
    }

    @MessageField(name = "min")
    public int getMinRank() {
        return ranks.size() == 1 ? ranks.get(0) : -1;
    }

    @MessageField(name = "max")
    public int getMaxRank() {
        return ranks.size() == 2 ? ranks.get(1) : -1;
    }

    @MessageField(name = "r")
    public List<Reward> getRewards() {
        return rewards;
    }

}