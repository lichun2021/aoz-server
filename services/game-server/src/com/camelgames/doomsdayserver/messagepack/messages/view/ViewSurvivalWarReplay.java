package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewSurvivalWarReplay extends MessageBase {
    @MessageField(name = "wid")
    public long warId;

    @MessageField(name = "a")
    public String alli;

    @MessageField(name = "sw_s")
    public Long seasonIdx;

    @MessageField(name = "sw_l")
    public Long loopIdx;

    @MessageField(name = "r")
    public Integer rank;
}
