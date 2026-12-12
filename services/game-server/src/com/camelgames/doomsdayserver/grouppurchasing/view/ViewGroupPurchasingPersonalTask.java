package com.camelgames.doomsdayserver.grouppurchasing.view;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

import java.util.List;

public class ViewGroupPurchasingPersonalTask extends MessageBase {

    @MessageField(name = "t")
    public Integer target;
    
    @MessageField(name = "r")
    public List<Reward> rewards = Lists.newArrayList();
    
    @MessageField(name = "tck")
    public Reward ticket;
    
    @MessageField(name = "s")
    public Integer status;

    @MessageField(name = "i_n")
    public Boolean isNew;
}
