package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewUnrivaledEmergencyEvent extends MessageBase {

    @MessageField(name = "e_id")
    public int eventId;

    @MessageField(name = "s")
    public int status;
}
