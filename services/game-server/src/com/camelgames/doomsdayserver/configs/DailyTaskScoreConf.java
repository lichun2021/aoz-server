package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class DailyTaskScoreConf extends MessageBase {

    private int id;
    private int scoreGear;
    private int level;
    private List<Reward> rewards = Lists.newArrayList();

    public DailyTaskScoreConf() {

    }

    public void init(Row row) {
        this.id = row.getCellByName("id").getInt(0);
        this.scoreGear = row.getCellByName("scoregear").getInt(0);
        this.level = ConfUtil.getDataLevel(row.getCellByName("level").getInt(0));
        for (int i = 1; i <= 10; i++) {
            int rid = row.getCellByName("rewardGid" + i).getInt(0);
            if (rid > 0) {
                int rcount = row.getCellByName("rewardAmount" + i).getInt(0);
                int rlevel = ConfUtil.getDataLevel(row.getCellByName("rewardLvl" + i).getInt(0));
                this.rewards.add(new Reward(rid, rlevel, rcount));
            }
        }
    }

    @MessageField(name = "id")
    public int getId() {
        return id;
    }

    @MessageField(name = "sg")
    public int getScoreGear() {
        return scoreGear;
    }

    @MessageField(name = "rws")
    public List<Reward> getRewards() {
        return rewards;
    }

    @MessageField(name = "lvl")
    public int getLevel() {
        return level;
    }

}
