package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewShareUraniumWishCard extends MessageBase implements ArrayView {

    @MessageField(name = "u_id")
    public long userId;
    @MessageField(name = "c")
    public int count;

    @Override
    public Object getUniqueKey() {
        return userId;
    }
}
