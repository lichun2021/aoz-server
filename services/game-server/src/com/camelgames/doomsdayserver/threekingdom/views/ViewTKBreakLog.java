package com.camelgames.doomsdayserver.threekingdom.views;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewTKBreakLog extends MessageBase {

    @MessageField(name = "t", comments = "类型：1破坏，2受损")
    public int type;
    
    @MessageField(name = "ts")
    public int time;
    
    @MessageField(name = "aname")
    public String alliName;
    
    @MessageField(name = "uname")
    public String userName;
    
    @MessageField(name = "did", comments = "装置id")
    public int id;
    
    @MessageField(name = "msg")
    public String msg;
    
    @MessageField(name = "v")
    public int value;
    
    @MessageField(name = "n")
    public String name;
}
