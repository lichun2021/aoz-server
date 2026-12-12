package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewSharePos extends MessageBase {

    @MessageField(name = "g")
    public int gid;

    @MessageField(name = "x")
    public int x;

    @MessageField(name = "y")
    public int y;

    @MessageField(name = "d")
    public String desc;
    
    @MessageField(name = "s")
    public Integer serverId;

}
