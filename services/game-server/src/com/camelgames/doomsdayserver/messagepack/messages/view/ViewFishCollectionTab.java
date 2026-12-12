package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewFishCollectionTab extends MessageBase {

    @MessageField(name = "s")
    public int star;
    @MessageField(name = "c")
    public int count;
    @MessageField(name = "t")
    public int total;
}
