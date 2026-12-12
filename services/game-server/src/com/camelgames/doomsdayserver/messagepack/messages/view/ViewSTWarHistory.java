package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewSTWarHistory extends MessageBase {

    @MessageField(name = "wid")
    public Long warId;

    @MessageField(name = "t")
    public Integer startTime;

    @MessageField(name = "w")
    public Boolean win;

    @MessageField(name = "k1")
    public String kingdom1;

    @MessageField(name = "s1")
    public Long score1;

    @MessageField(name = "k2")
    public String kingdom2;

    @MessageField(name = "s2")
    public Long score2;

}
