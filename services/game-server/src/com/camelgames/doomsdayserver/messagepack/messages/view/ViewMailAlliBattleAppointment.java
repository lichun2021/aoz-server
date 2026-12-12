package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailAlliBattleAppointment extends MessageBase {

    @MessageField(name = "wid")
    public Long warId;

    @MessageField(name = "atk")
    public String atk;

    @MessageField(name = "def")
    public String def;

}
