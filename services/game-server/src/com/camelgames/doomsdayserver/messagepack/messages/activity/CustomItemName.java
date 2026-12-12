package com.camelgames.doomsdayserver.messagepack.messages.activity;

import com.camelgames.doomsdayserver.messagepack.messages.view.ArrayView;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class CustomItemName extends MessageBase implements ArrayView {

    @MessageField(name = "gid")
    public int gid;

    @MessageField(name = "n")
    public String name;

    @Override
    public Object getUniqueKey() {
        // TODO Auto-generated method stub
        return null;
    }

}
