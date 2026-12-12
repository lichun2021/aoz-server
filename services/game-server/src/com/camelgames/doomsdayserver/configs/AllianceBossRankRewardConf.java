package com.camelgames.doomsdayserver.configs;

import java.util.Collections;
import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.doomsdayserver.bean.Reward;

public class AllianceBossRankRewardConf extends MessageBase {
    private int rank;
    private int endRank;
    private List<Reward> rewards;
    private List<Reward> chiefRewards;
    private int alliancePopularity;
    private int alliancePopularity1;
	private int alliancePopularity2;

	public void init(Row row) {
        rank = endRank = row.getInt("ind");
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
    
    public void setAlliancePopularity(int alliancePopularity) {
		this.alliancePopularity = alliancePopularity;
	}
    
    @MessageField(name = "a_p")
    public int getAlliancePopularity() {
		return alliancePopularity;
	}
    
    @MessageField(name = "a_p1")
    public int getAlliancePopularity1() {
		return alliancePopularity1;
	}

	public void setAlliancePopularity1(int alliancePopularity1) {
		this.alliancePopularity1 = alliancePopularity1;
	}

	@MessageField(name = "a_p2")
	public int getAlliancePopularity2() {
		return alliancePopularity2;
	}

	public void setAlliancePopularity2(int alliancePopularity2) {
		this.alliancePopularity2 = alliancePopularity2;
	}

    public void setRank(int rank) {
        this.rank = rank;
    }

    public void setEndRank(int endRank) {
        this.endRank = endRank;
    }

    public void setRewards(List<Reward> rewards) {
        this.rewards = rewards;
    }

    @MessageField(name = "crs")
    public List<Reward> getChiefRewards() {
        return chiefRewards;
    }

    public void setChiefRewards(List<Reward> chiefRewards) {
        this.chiefRewards = chiefRewards;
    }

}
