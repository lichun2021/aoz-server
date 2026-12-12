package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailCrossWarStart extends MessageBase {
    @MessageField(name = "m_p")
    public Integer min_power;
}