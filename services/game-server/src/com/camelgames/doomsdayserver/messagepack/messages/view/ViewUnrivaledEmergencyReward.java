package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewUnrivaledEmergencyReward extends MessageBase {

    @MessageField(name = "f_e_c")
    public int finishEventCount;

    @MessageField(name = "s")
    public int status;
}
