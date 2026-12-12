package com.camelgames.doomsdayserver.messagepack.messages.view.teamracing;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewTeamRacingTeam extends MessageBase {

    @MessageField(name = "sid", comments = "服务器ID")
    public long serverId;

    @MessageField(name = "tid", comments = "队伍ID")
    public long teamId;

    @MessageField(name = "n", comments = "队伍名")
    public String teamName;

    @MessageField(name = "l", comments = "队伍语言")
    public int lang;

    @MessageField(name = "crs", comments = "通用排行榜积分")
    public Long teamScore;

    @MessageField(name = "t_r_i", comments = "通用排行榜名次,-1不显示队伍的名次,此数值在100内")
    public Integer teamRankIndex = -1;

    @MessageField(name = "r_l", comments = "成员列表")
    public List<ViewTeamUserSimple> members = Lists.newArrayList();

    @MessageField(name = "a_l", comments = "申请的成员信息列表")
    public List<ViewTeamUserSimple> applyUser = Lists.newArrayList();

    @MessageField(name = "l_c", comments = "限制资质,服务器数值0-C,1-B,2-A,3-S")
    public int limitColor;

    @MessageField(name = "l_l", comments = "限制等级,服务器数值 0-1,...")
    public int limitLevel;



    /*@MessageField(name = "mr", comments = "我的队伍的排名数据,仅当有数据时,标识自己的队伍在榜里面")
    public Integer myTeamRank;*/

}
