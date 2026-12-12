package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewDiamond extends MessageBase implements ArrayView {

    @MessageField(name = "id")
    public Long id;

    @MessageField(name = "gid")
    public Integer gid;

    @MessageField(name = "lv")
    public Integer level;

    @MessageField(name = "c")
    public Integer count;
    
    @Override
    public Object getUniqueKey() {
        return id;
    }

}
