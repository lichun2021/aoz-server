package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailRankIconBox extends MessageBase {
    @MessageField(name = "rank")
    public int rank;

    @MessageField(name = "r_t")
    public int rankType;

}
