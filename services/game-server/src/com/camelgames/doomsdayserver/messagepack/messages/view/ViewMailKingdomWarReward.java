package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailKingdomWarReward extends MessageBase {

    @MessageField(name = "f_name")
    public String allianceFullName;

    @MessageField(name = "s_name")
    public String allianceShortName;

    @MessageField(name = "w")
    public Boolean win;

    @MessageField(name = "s")
    public int score;

}
