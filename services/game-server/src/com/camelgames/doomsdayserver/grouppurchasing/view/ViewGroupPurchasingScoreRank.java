package com.camelgames.doomsdayserver.grouppurchasing.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

public class ViewGroupPurchasingScoreRank extends MessageBase {
    @MessageField(name = "u")
    public ViewUserSimple user;
    
    @MessageField(name = "l")
    public int like;
    
    @MessageField(name = "bl")
    public boolean bLike;
}
