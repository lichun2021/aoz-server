package com.camelgames.doomsdayserver.configs;

import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;

public class InCityTDRewardsConf extends MessageBase {
    int id;
    int minPoints;
    int maxPoints;
    int level;
    List<Reward> rewards;

    public void init(Row row) {
        this.id = row.getInt("id");
        this.minPoints = row.getInt("minPoints");
        this.maxPoints = row.getInt("maxPoints");
        this.level = row.getInt("level");
        rewards = ConfUtil.parseRewardStr(row.getCellByName("rewards").getString());
        rewards = Collections.unmodifiableList(rewards);
    }

    public int getId() {
        return id;
    }

    public int getMinPoints() {
        return minPoints;
    }
    
    public int getMaxPoints() {
        return maxPoints;
    }

    public int getLevel() {
        return level;
    }

    public List<Reward> getRewards() {
        return rewards;
    }

}
