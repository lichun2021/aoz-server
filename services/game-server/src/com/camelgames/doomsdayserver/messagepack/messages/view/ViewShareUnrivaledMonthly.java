package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewShareUnrivaledMonthly extends MessageBase {

    @MessageField(name = "sc")
    public int score;
}
