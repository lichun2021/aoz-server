package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewSharePvpRally  extends MessageBase {

    @MessageField(name = "id")
    public long id;
    
    @MessageField(name = "s")
    public int serverId;
    
    @MessageField(name = "x")
    public int x;

    @MessageField(name = "y")
    public int y;

    @MessageField(name = "n")
    public String name;
    
    @MessageField(name = "i_c")
    public boolean isCrossWar;
}
