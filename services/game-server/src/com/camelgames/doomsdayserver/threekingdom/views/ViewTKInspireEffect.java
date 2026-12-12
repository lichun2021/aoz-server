package com.camelgames.doomsdayserver.threekingdom.views;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewTKInspireEffect extends MessageBase {
    
    @MessageField(name = "id")
    public Integer id;
    
    @MessageField(name = "msg")
    public String msg;
    
    @MessageField(name = "r")
    public String resource;
    
    @MessageField(name = "v")
    public Integer value;
    
    @MessageField(name = "l")
    public Integer level;
    
    @MessageField(name = "d_v")
    public Integer destroyValue;
    
    @MessageField(name = "d_l")
    public Integer destroyLevel;
    
}
