package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.bean.Reward;

import java.util.Collections;
import java.util.List;

public class AllianceTreasurePersonalRewardConf {
    private int personalRewardId;
    private long mojo;
    private List<Reward> personalRewards;
    private boolean isNew;
    
    public AllianceTreasurePersonalRewardConf() {}
    
    public AllianceTreasurePersonalRewardConf(Row row) {
        personalRewardId = row.getCellByName("personalRewardID").getInt();
        mojo = row.getCellByName("mojo").getLong();
        personalRewards = ConfUtil.parseRewardStr(row.getCellByName("personalReward").getString());
        personalRewards = Collections.unmodifiableList(personalRewards);
        isNew = row.getInt("new", 0) == 1;
    }
    
    public int getLevel() {
        return personalRewardId;
    }
    
    public long getMojo() {
        return mojo;
    }
    
    public List<Reward> getPersonalRewards() {
        return personalRewards;
    }

    public boolean isNew() {
        return isNew;
    }
}
