package com.camelgames.doomsdayserver.messagepack.messages.view.teamracing;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewTeamScoreRwd extends MessageBase {

    @MessageField(name = "sc", comments = "分值")
    public int score;

    @MessageField(name = "r", comments = "奖励")
    public List<Reward> rwds = Lists.newArrayList();

    @MessageField(name = "s", comments = "状态:0表示未领取 1:表示可以领取 2:表示已经领取")
    public int status;

}