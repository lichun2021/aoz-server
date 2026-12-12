package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewEndlessOrdnanceUserItem extends MessageBase {

    @MessageField(name = "id")
    public Integer id;

    @MessageField(name = "gid")
    public Integer gid;

    @MessageField(name = "lvl")
    public Integer level;

    @MessageField(name = "c")
    public Integer count;
    
}
