package com.camelgames.doomsdayserver.messagepack.messages.view.teamracing;

import java.io.Serializable;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewTeamUserSimple extends MessageBase implements Serializable {

    @MessageField(name = "id")
    public Long id;

    @MessageField(name = "afn")
    public String allianceFullName;

    @MessageField(name = "asn")
    public String allianceShortName;

    @MessageField(name = "nick")
    public String name;

    @MessageField(name = "icon")
    public Long icon;

    @MessageField(name = "cus_icon")
    public Long customIcon;

    @MessageField(name = "i_b")
    public Integer iconBox = 0;


    @MessageField(name = "server_id")
    public Integer serverId; //

    @MessageField(name = "trr", comments = "组队竞赛中的角色,1=队长, 0=队员,")
    public Integer teamRacingRole;

    @MessageField(name = "trm", comments = "组队竞赛中的mvp角色,1=是, 0/没有=不是,")
    public Integer teamRacingMvp;

    @MessageField(name = "trml", comments = "组队竞赛中的车辆等级")
    public Integer teamRacingMotorLevel;

    @MessageField(name = "trmc", comments = "组队竞赛中的车辆品质")
    public Integer teamRacingMotorColor;

    @MessageField(name = "trms", comments = "组队竞赛中的用户的最高分")
    public Long teamRacingMotorMaxScore;

    @MessageField(name = "trror", comments = "用户当前选择车辆的油量rate")
    public Float teamRacingRoleOilRate;

    @MessageField(name = "trrsr", comments = "用户当前选择车辆的速度rate")
    public Float teamRacingRoleSpeedRate;
}
