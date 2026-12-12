package com.camelgames.doomsdayserver.messagepack.messages.view.teamracing;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.google.common.collect.Lists;

public class ViewTeamRacingMember extends MessageBase {

    @MessageField(name = "tid", comments = "队伍ID")
    public long teamId;

    @MessageField(name = "n", comments = "队伍名")
    public String teamName;

    @MessageField(name = "l", comments = "队伍语言")
    public int lang;

    @MessageField(name = "mates", comments = "队员")
    public List<ViewUserSimple> mates = Lists.newArrayList();

    @MessageField(name = "crs", comments = "通用排行榜积分")
    public Long teamScore;

    @MessageField(name = "cri", comments = "通用排行榜排名")
    public Integer teamRankIndex;

    @MessageField(name = "r_l", comments = "成员列表")
    public List<ViewUserSimple> members = Lists.newArrayList();

}
