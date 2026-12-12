package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewWebPaymentPack extends MessageBase {

    @MessageField(name = "gid")
    public int gid;

    @MessageField(name = "b_c")
    public int buyCount;
}
