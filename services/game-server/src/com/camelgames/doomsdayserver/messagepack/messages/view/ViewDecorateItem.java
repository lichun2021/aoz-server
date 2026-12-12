package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewDecorateItem extends MessageBase implements ArrayView {
    @MessageField(name = "id")
    public long id;
    @MessageField(name = "g")
    public int gid;
    @MessageField(name = "l")
    public int level;
    @MessageField(name = "c")
    public int count;
    
    @Override
    public Object getUniqueKey() {
        return id;
    }

}
