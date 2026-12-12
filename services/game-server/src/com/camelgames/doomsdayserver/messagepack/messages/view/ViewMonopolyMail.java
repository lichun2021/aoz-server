package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMonopolyMail extends MessageBase {
    @MessageField(name = "t")
    public Integer type;
    @MessageField(name = "tt")
    public String title;
    @MessageField(name = "c")
    public String content;
}
