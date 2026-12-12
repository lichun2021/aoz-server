package com.camelgames.doomsdayserver.grouppurchasing.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewGroupPurchasingMail extends MessageBase {
    @MessageField(name = "t")
    public Integer type;
    @MessageField(name = "r")
    public Integer rank;
    @MessageField(name = "s")
    public Integer score;
    @MessageField(name = "tt")
    public String title;
    @MessageField(name = "c")
    public String content;
    @MessageField(name = "b")
    public Integer buffGid;
}
