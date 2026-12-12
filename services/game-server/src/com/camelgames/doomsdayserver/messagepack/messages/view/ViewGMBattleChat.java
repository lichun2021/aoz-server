package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewGMBattleChat extends MessageBase {

    @MessageField(name = "id")
    public Long id;
    
    @MessageField(name = "ts")
    public Long time;
    
    @MessageField(name = "txt")
    public String text;
    
    @MessageField(name = "emj")
    public Integer emoji;
}
