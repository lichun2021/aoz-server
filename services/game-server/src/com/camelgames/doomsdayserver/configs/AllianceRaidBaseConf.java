package com.camelgames.doomsdayserver.configs;

import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class AllianceRaidBaseConf extends MessageBase {

    @MessageField(name = "g")
    public int group;

    @MessageField(name = "rew")
    public List<Reward> winBaseReward = Lists.newArrayList();

    public List<Reward> winExtraReward = Lists.newArrayList();

    public List<Reward> loseReward = Lists.newArrayList();

    public AllianceRaidBaseConf() {

    }

    public void init(Row row) {
        this.group = row.getCellByName("group").getInt();
        ConfUtil.parseReward(row.getCellByName("winBaseReward").getString(), winBaseReward);
        winBaseReward = Collections.unmodifiableList(winBaseReward);

        ConfUtil.parseReward(row.getCellByName("winExtraReward").getString(), winExtraReward);
        winExtraReward = Collections.unmodifiableList(winExtraReward);

        ConfUtil.parseReward(row.getCellByName("loseReward").getString(), loseReward);
        loseReward = Collections.unmodifiableList(loseReward);
    }

    public int getGroup() {
        return group;
    }

    public List<Reward> getWinBaseReward() {
        return winBaseReward;
    }

    public List<Reward> getWinExtraReward() {
        return winExtraReward;
    }

    public List<Reward> getLoseReward() {
        return loseReward;
    }

}
