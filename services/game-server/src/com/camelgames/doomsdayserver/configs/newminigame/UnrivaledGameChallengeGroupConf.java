package com.camelgames.doomsdayserver.configs.newminigame;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;

import java.util.List;

public class UnrivaledGameChallengeGroupConf {
    private int id;
    private List<Reward> rewards;

    public void init(Row row) {
        id = row.getInt("levelid");
        rewards = ConfUtil.parseRewardStr(row.getString("reward"));
    }

    public int getId() {
        return id;
    }

    public List<Reward> getRewards() {
        return rewards;
    }
}
