package com.camelgames.doomsdayserver.valleywar.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;


public class ViewValleyWarMatchingMap extends MessageBase {
    
    @MessageField(name = "g_32")
    public List<ViewValleyWarAlliMsg> group32 = Lists.newArrayList();

    @MessageField(name = "g_16")
    public List<Long> group16 = Lists.newArrayList();

    @MessageField(name = "g_8")
    public List<Long> group8 = Lists.newArrayList();

    @MessageField(name = "g_4")
    public List<Long> group4 = Lists.newArrayList();
    
    @MessageField(name = "g_2")
    public List<Long> group2 = Lists.newArrayList();

    @MessageField(name = "g_1")
    public List<Long> group1 = Lists.newArrayList();
  
}
