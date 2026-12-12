package com.camelgames.doomsdayserver.messagepack.messages.view.teamracing;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewTeamRacingTeamSimple extends MessageBase {

    @MessageField(name = "tid", comments = "队伍ID")
    public long teamId;

    @MessageField(name = "n", comments = "队伍名")
    public String teamName;

    @MessageField(name = "l", comments = "队伍语言")
    public int lang;

    @MessageField(name = "crs", comments = "通用排行榜积分")
    public Long teamScore;

    @MessageField(name = "r_l", comments = "队长")
    public List<ViewTeamUserSimple> members = Lists.newArrayList();

    @MessageField(name = "l_c", comments = "入队的color限制")
    public int colorLimit;


}
