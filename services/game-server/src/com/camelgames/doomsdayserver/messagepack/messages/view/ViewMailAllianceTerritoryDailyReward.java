package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailAllianceTerritoryDailyReward extends MessageBase {

    @MessageField(name = "f_name")
    public String fullName;

    @MessageField(name = "s_name")
    public String shortName;

    @MessageField(name = "t")
    public int territory;

}
