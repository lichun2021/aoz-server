package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewCrossKingdomWarHistoryDetail extends MessageBase {

    @MessageField(name = "wid")
    public Long warId;

    @MessageField(name = "w")
    public Boolean win;

    @MessageField(name = "svr_id")
    public Integer serverId;

    @MessageField(name = "kn")
    public String kingName;

    @MessageField(name = "wt")
    public Integer warTime;

    @MessageField(name = "s")
    public Integer score;
    
    @MessageField(name = "atk")
    public Boolean attack;

}
