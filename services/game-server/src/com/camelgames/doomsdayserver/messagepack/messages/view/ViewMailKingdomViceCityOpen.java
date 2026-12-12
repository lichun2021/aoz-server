package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailKingdomViceCityOpen extends MessageBase {

    @MessageField(name = "s_t")
    public Integer startTime;
}
