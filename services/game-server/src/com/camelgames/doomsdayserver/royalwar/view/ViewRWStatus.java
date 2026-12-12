package com.camelgames.doomsdayserver.royalwar.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewRWStatus extends MessageBase {
    @MessageField(name = "w", client = false)
    public Long warId;

    @MessageField(name = "status", comments = "战斗场次状态 详情见RoyalWarStatus")
    public Integer status;

    @MessageField(name = "st", comments = "活动开启时间")
    public Integer startTime;

    @MessageField(name = "et", comments = "当前状态下的结束时间")
    public Integer endTime;

    @MessageField(name = "j", comments = "是否参加本场战斗")
    public Integer join; // 0:不在战场 1:在战场

    @MessageField(name = "sv", client = false)
    public Integer serverId;

    @MessageField(name = "jm")
    public Integer joinMojo;

    @MessageField(name = "ai", client = false)
    public Long activityId;

    @MessageField(name = "ait", client = false)
    public Integer activityFinishTime;

    @MessageField(name = "nfst", comments = "下一场战斗开始时间")
    public Integer nextFightStartTime;

    @MessageField(name = "f_c", comments = "当前阶段参与该活动的次数")
    public Integer fightCount;

    @MessageField(name = "c_f_j", comments = "是否参与过当前场次")
    public Boolean currentFightJoined;
}
