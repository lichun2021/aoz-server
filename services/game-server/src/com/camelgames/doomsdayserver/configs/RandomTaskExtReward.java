package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class RandomTaskExtReward extends MessageBase {
    int id;
    int weight;
    List<Reward> rewards;

    public RandomTaskExtReward() {
    }

    public RandomTaskExtReward(Row row) {
        id = row.getCellByName("RewardID").getInt();
        weight = row.getCellByName("RandomWeight").getInt();

        rewards = new ArrayList<Reward>();
        for (int index = 1; index <= 4; index++) {
            int gid = row.getCellByName("rewardGid" + index).getInt(0);
            if (gid > 0) {
                int level = ConfUtil.getDataLevel(row.getCellByName("rewardLvl" + index).getInt(0));
                int count = row.getCellByName("rewardAmount" + index).getInt(0);
                rewards.add(new Reward(gid, level, count));
            }
        }

    }

    @MessageField(name = "id")
    public int getId() {
        return id;
    }

    @MessageField(name = "w")
    public int getWeight() {
        return weight;
    }

    @MessageField(name = "rew")
    public List<Reward> getRewards() {
        return rewards;
    }

}
