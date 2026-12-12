package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailAllianceRaidReward extends MessageBase {

    @MessageField(name = "g")
    public Integer group;

    @MessageField(name = "b_t")
    public Integer battleTime;

    @MessageField(name = "w")
    public Boolean win;

}
