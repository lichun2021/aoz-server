package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewRankInfo extends MessageBase{
   
    @MessageField(name = "id")
    public long id;
    
    @MessageField(name = "r")
    public MessageBase info = new MessageBase();
    
    @MessageField(name = "l_r")
    public List<MessageBase> ranks = Lists.newArrayList();
    
    @MessageField(name = "time")
    public int  timestamp ;
    
    
    
    
    
}