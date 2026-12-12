package com.camelgames.doomsdayserver.messagepack.messages.activity;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ActivityScorePoint extends MessageBase{
    @MessageField(name = "gid")
    public Integer gid;
    
    @MessageField(name = "lv")
    public long level; 
    
    @MessageField(name = "c")
    public int count;

    @MessageField(name = "sc")
    public int score; 

    @MessageField(name = "sc2")
    public int score2;
}
