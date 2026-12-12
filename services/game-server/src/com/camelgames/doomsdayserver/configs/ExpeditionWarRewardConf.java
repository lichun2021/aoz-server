package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.messages.MessageBase;
import com.google.common.collect.Lists;

import java.util.List;

public class ExpeditionWarRewardConf extends MessageBase {

    long min;
    long max;
    public List<Reward> reward = Lists.newArrayList();
    public List<Reward> baseReward = Lists.newArrayList();
    int alliancePopularity;
    int alliancePopularity1;
	int alliancePopularity2;

	public ExpeditionWarRewardConf() {

    }

    public void init(Row row) {
        min = row.getCellByName("min").getLong(0);
        max = row.getCellByName("max").getLong(0);
        reward = ConfUtil.parseRewardStr(row.getCellByName("reward").getString());
        String baseRewardStr = row.getCellByName("baseReward").getString();
        if (! StringUtil.isNullOrTrimEmpty(baseRewardStr)) {
            baseReward = ConfUtil.parseRewardStr(baseRewardStr);
        }
        alliancePopularity = row.getCellByName("alliance_popularity").getInt(0);
        alliancePopularity1 = row.getCellByName("alliance_popularity1").getInt(0);
        alliancePopularity2 = row.getCellByName("alliance_popularity2").getInt(0);
    }

    public long getMin() {
        return min;
    }

    public long getMax() {
        return max;
    }

    public List<Reward> getReward() {
        return Lists.newArrayList(reward);
    }

    public List<Reward> getBaseReward() {
        return Lists.newArrayList(baseReward);
    }
    
    public int getAlliancePopularity() {
		return alliancePopularity;
	}
    
    public int getAlliancePopularity1() {
		return alliancePopularity1;
	}

	public int getAlliancePopularity2() {
		return alliancePopularity2;
	}



    public AllianceBossRankRewardConf toView() {
        AllianceBossRankRewardConf view = new AllianceBossRankRewardConf();
        view.setRank((int) this.min);
        view.setEndRank((int) this.max);
        view.setRewards(this.reward);
        view.setAlliancePopularity(this.alliancePopularity);
        view.setAlliancePopularity1(this.alliancePopularity1);
        view.setAlliancePopularity2(this.alliancePopularity2);
        return view;
    }

}
