package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailRandomTask extends MessageBase {

    @MessageField(name = "af")
    public Boolean allFinished;

}