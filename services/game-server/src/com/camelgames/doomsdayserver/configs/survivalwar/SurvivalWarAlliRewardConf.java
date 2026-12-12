package com.camelgames.doomsdayserver.configs.survivalwar;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

/**
 * 地格争夺战-联盟段位奖励-赛季结束时发
 */
public class SurvivalWarAlliRewardConf extends MessageBase {
    private int rank;
    private int bigRank;
    private int star;
    private String text;
    private int score;
    private List<Reward> rewards;
    private List<Reward> rewardsR4R5;
    private int buildingGid;
    private int popularity;
    private int inherit;
    private int prot;

    public SurvivalWarAlliRewardConf() {
        this.rewards = Lists.newArrayList();
        this.rewardsR4R5 = Lists.newArrayList();
    }

    public void init(Row row) {
        this.rank = row.getInt("rank");
        this.bigRank = row.getInt("bigRank");
        this.star = row.getInt("stars");
        this.text = row.getString("text");
        this.score = row.getInt("score");
        this.rewards = ConfUtil.parseRewardStr(row.getString("rewards"));
        this.rewardsR4R5 = ConfUtil.parseRewardStr(row.getString("rewardsR4R5"));
        this.buildingGid = row.getInt("rewards_building");
        this.popularity = row.getInt("rewards_popularity");
        this.inherit = row.getInt("inherit");
        this.prot = row.getInt("protect");
    }

    @MessageField(name = "rank")
    public int getRank() {
        return rank;
    }

    @MessageField(name = "big_rank")
    public int getBigRank() {
        return bigRank;
    }

    @MessageField(name = "star")
    public int getStar() {
        return star;
    }

    @MessageField(name = "text")
    public String getText() {
        return text;
    }

    @MessageField(name = "s")
    public int getScore() {
        return score;
    }

    @MessageField(name = "r")
    public List<Reward> getRewards() {
        return rewards;
    }

    @MessageField(name = "r_r4r5")
    public List<Reward> getRewardsR4R5() {
        return rewardsR4R5;
    }

    @MessageField(name = "build_gid")
    public int getBuildingGid() {
        return buildingGid;
    }

    @MessageField(name = "popu")
    public int getPopularity() {
        return popularity;
    }

    @MessageField(name = "inh")
    public int getInherit() {
        return inherit;
    }

    @MessageField(name = "pro")
    public int getProt() {
        return prot;
    }

}
