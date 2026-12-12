package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewUserTag extends MessageBase implements ArrayView {
    @MessageField(name = "id")
    public Long id;
    @MessageField(name = "x")
    public Integer x;
    @MessageField(name = "y")
    public Integer y;
    @MessageField(name = "n")
    public String name;
    @MessageField(name = "d")
    public String desc;
    @MessageField(name = "t")
    public Integer tag;

    @Override
    public Object getUniqueKey() {
        return this.id;
    }
}
