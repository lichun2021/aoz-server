package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewBadgeBuff extends MessageBase implements ArrayView {

    @MessageField(name = "id")
    public Long id;
    @MessageField(name = "gid")
    public Integer gid;
    @MessageField(name = "level")
    public Integer level;

    @Override
    public Object getUniqueKey() {
        return id;
    }

}
