package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;

public class WorshipUserConf extends MessageBase {
    private int id;
    private List<Reward> rewards = new ArrayList<Reward>();

    public void init(Row row) {
        id = row.getCellByName("id").getInt(0);
        for (int i = 1; i <= 10; i++) {
            int rid = row.getCellByName("rewardGid" + i).getInt(0);
            if (rid > 0) {
                int rcount = row.getCellByName("rewardAmount" + i).getInt(0);
                int rlevel = ConfUtil.getDataLevel(row.getCellByName("rewardLvl" + i).getInt(0));
                this.rewards.add(new Reward(rid, rlevel, rcount));
            }
        }
    }

    public int getId() {
        return id;
    }

    public List<Reward> getRewards() {
        return rewards;
    }

}
