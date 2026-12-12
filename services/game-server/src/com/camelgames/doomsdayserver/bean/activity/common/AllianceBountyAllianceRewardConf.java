package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class AllianceBountyAllianceRewardConf extends MessageBase {
    private int index;
    private long groupBounty;
    private int rank;
    private List<Reward> rewards;
    
    public AllianceBountyAllianceRewardConf() {}
    
    public AllianceBountyAllianceRewardConf(Row row) {
        index = row.getCellByName("index").getInt();
        groupBounty = row.getCellByName("groupBountyMilestone").getLong();
        rank = row.getCellByName("allianceRanking").getInt();
        rewards = ConfUtil.parseRewardStr(row.getCellByName("rankingReward").getString());
    }
    
    @MessageField(name = "idx", comments = "索引")
    public int getIndex() {
        return index;
    }
    
    @MessageField(name = "b", comments = "赏金要求")
    public long getGroupBounty() {
        return groupBounty;
    }
    
    @MessageField(name = "rnk", comments = "组内排名")
    public int getRank() {
        return rank;
    }
    
    @MessageField(name = "rwd", comments = "奖励")
    public List<Reward> getRewards() {
        return rewards;
    }
}
