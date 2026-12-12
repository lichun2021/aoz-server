package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewLWStatus extends MessageBase {

    @MessageField(name = "w", client = false)
    public Long warId;

    @MessageField(name = "s")
    public Integer status;

    @MessageField(name = "t")
    public Integer timeLeft;

    @MessageField(name = "j", client = false)
    public Integer join; // 0:不在战场 1:在战场

    @MessageField(name = "et", client = false)
    public Integer endTime;

    @MessageField(name = "sv", client = false)
    public Integer serverId;

    @MessageField(name = "fj")
    public Integer freeJoin;

    @MessageField(name = "ai", client = false)
    public Long activityId;
    
    @MessageField(name = "ait", client = false)
    public Integer activityFinishTime;
    
    @MessageField(name = "jn")
    public Integer joinNum;

}
