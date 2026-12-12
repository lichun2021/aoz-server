package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class AlliancePopularityRewardConf extends MessageBase {

    int count;
    List<Reward> rewards;
    int allianceBuffGid;

    public void init(Row row) {
        count = row.getCellByName("count").getInt();
        rewards = ConfUtil.parseRewardStr(row.getCellByName("reward").getString());
        allianceBuffGid = row.getCellByName("allianceRewards").getInt();
    }

    @MessageField(name = "count")
    public int getCount() {
        return count;
    }
    
    @MessageField(name = "rewards")
    public List<Reward> getRewards() {
		return rewards;
	}
    
    @MessageField(name = "alli_rewards")
    public int getAllianceBuffGid() {
		return allianceBuffGid;
	}
}
