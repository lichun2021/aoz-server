package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMainCityBPMail extends MessageBase {
    @MessageField(name = "tt")
    public String title;
    @MessageField(name = "c")
    public String content;
}
