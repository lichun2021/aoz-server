package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailAlliancePopularityReward extends MessageBase {

    @MessageField(name = "f_name")
    public String fullName;

    @MessageField(name = "s_name")
    public String shortName;

    @MessageField(name = "m")
    public int month;
    @MessageField(name = "s_id")
    public int seasonId;
    @MessageField(name = "p")
    public int popularity;

}
