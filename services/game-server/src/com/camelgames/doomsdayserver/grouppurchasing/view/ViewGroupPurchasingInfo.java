package com.camelgames.doomsdayserver.grouppurchasing.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewGroupPurchasingInfo extends MessageBase {
    
    @MessageField(name = "s")
    public Integer score;
    
    @MessageField(name = "p")
    public Double price;
    
    @MessageField(name = "o")
    public Integer off;
    
    @MessageField(name = "d")
    public Integer discount;
}
