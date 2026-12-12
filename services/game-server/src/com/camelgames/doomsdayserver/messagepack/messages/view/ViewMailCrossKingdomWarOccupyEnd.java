package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailCrossKingdomWarOccupyEnd extends MessageBase {

    @MessageField(name = "occ_t")
    public Integer occupyType;

    @MessageField(name = "s1")
    public String str1;

    @MessageField(name = "s2")
    public String str2;

    @MessageField(name = "s3")
    public String str3;
}
