package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewSkill extends MessageBase implements ArrayView {

    @MessageField(name = "id")
    public Long id;

    @MessageField(name = "gid")
    public Integer gid;

    @MessageField(name = "s")
    public Integer status;

    @MessageField(name = "st")
    public Integer startTime;

    @MessageField(name = "ft")
    public Integer finishTime;

    @Override
    public Object getUniqueKey() {
        return this.id;
    }

}
