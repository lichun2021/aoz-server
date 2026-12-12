package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class STWarRewardConf extends MessageBase {

    int min;
    int max;
    public List<Reward> reward = Lists.newArrayList();
    public List<Reward> baseReward = Lists.newArrayList();
    public List<Reward> cheifReward = Lists.newArrayList();

    public STWarRewardConf() {

    }

    public void init(Row row) {
        min = row.getCellByName("min").getInt(0);
        max = row.getCellByName("max").getInt(0);
        reward = ConfUtil.parseRewardStr(row.getCellByName("reward").getString());
        Cell baseCell = row.getCellByName("baseReward");
        if (baseCell != Cell.Null) {
            baseReward = ConfUtil.parseRewardStr(baseCell.getString());
        }
        baseCell = row.getCellByName("cheifReward");
        if (baseCell != Cell.Null) {
            cheifReward = ConfUtil.parseRewardStr(baseCell.getString());
        }
    }

    @MessageField(name = "min")
    public int getMin() {
        return min;
    }

    @MessageField(name = "max")
    public int getMax() {
        return max;
    }

    @MessageField(name = "r")
    public List<Reward> getReward() {
        return Lists.newArrayList(reward);
    }

    public List<Reward> getBaseReward() {
        return Lists.newArrayList(baseReward);
    }

    public List<Reward> getCheifReward() {
        return cheifReward;
    }

    public AllianceBossRankRewardConf toView() {
        AllianceBossRankRewardConf view = new AllianceBossRankRewardConf();
        view.setRank(this.min);
        view.setEndRank(this.max);
        view.setRewards(this.reward);
        view.setChiefRewards(this.cheifReward);
        return view;
    }

}
