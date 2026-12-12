package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.google.common.collect.Lists;

public class AlliVsRewardConf extends MessageBase {

    private int id;
    private int rank;
    private List<Reward> rewardForPlayers = Lists.newArrayList();
    private List<Reward> rewardForOthers = Lists.newArrayList();

    public AlliVsRewardConf() {

    }

    public void init(Row row) {
        this.id = row.getCellByName("id").getInt();
        this.rank = row.getCellByName("rank").getInt();
        this.rewardForPlayers = ConfUtil.parseRewardStr(row.getCellByName("rewardForPlayers").getString());
        this.rewardForOthers = ConfUtil.parseRewardStr(row.getCellByName("rewardForOthers").getString());
    }

    public int getId() {
        return id;
    }

    public int getRank() {
        return rank;
    }

    public List<Reward> getRewardForPlayers() {
        return rewardForPlayers;
    }

    public List<Reward> getRewardForOthers() {
        return rewardForOthers;
    }

}
