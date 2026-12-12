package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewInCityWarActivityLevelReward;

import java.util.List;

public class InCityWarActivityLevelRewardConf {
    private int level;
    private List<Reward> rewards;

    public InCityWarActivityLevelRewardConf() {
        
    }

    public InCityWarActivityLevelRewardConf(Row row) {
        level = row.getCellByName("level").getInt();
        rewards = ConfUtil.parseRewardStr(row.getCellByName("level_reward").getString());
    }
    
    public ViewInCityWarActivityLevelReward toView() {
        ViewInCityWarActivityLevelReward view = new ViewInCityWarActivityLevelReward();
        view.level = this.level;
        view.rewards = this.rewards;
        return view;
    }

    public int getLevel() {
        return level;
    }

    public List<Reward> getRewards() {
        return rewards;
    }

}
