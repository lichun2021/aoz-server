package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewPet extends MessageBase {
    @MessageField(name = "n")
    public String name;
    @MessageField(name = "gid")
    public int gid;    
    @MessageField(name = "s")
    public int status;
    @MessageField(name = "xp")
    public int xp;
    @MessageField(name = "al")
    public int advanceLevel;
    @MessageField(name = "tl")
    public int timeLeft;
    @MessageField(name = "sta")
    public int stamina;      
    @MessageField(name = "idle")
    public boolean idle;  
}
