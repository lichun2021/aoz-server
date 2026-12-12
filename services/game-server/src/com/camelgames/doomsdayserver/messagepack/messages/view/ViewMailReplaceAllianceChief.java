package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailReplaceAllianceChief extends MessageBase {

    @MessageField(name = "p")
    public Boolean promote;// true :升职为盟主, false:降职为成员
}
