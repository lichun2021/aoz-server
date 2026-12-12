package com.camelgames.doomsdayserver.configs;

import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;

public class AllianceTreasureMilestoneRewardConf {
    private int milestoneId;
    private int milestoneType;
    private long milestoneScore;
    private  List<Reward> milestoneRewards;
    
    public AllianceTreasureMilestoneRewardConf() {}
    
    public AllianceTreasureMilestoneRewardConf(Row row) {
        milestoneId = row.getCellByName("milestoneID").getInt();
        milestoneType = row.getCellByName("milestoneType").getInt();
        milestoneScore = row.getCellByName("milestoneScore").getLong();
        milestoneRewards = ConfUtil.parseRewardStr(row.getCellByName("milestoneReward").getString());
        milestoneRewards = Collections.unmodifiableList(milestoneRewards);
    }
    
    public int getLevel() {
        return milestoneId;
    }
    
    public int getMilestoneType() {
        return milestoneType;
    }
    
    public long getMilestoneScore() {
        return milestoneScore;
    }
    
    public List<Reward> getMilestoneRewards() {
        return milestoneRewards;
    }
}
