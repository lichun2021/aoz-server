package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

public class ViewTaxLog extends MessageBase {
    @MessageField(name = "id")
    public Long id;
    @MessageField(name = "user")
    public ViewUserSimple user;
    @MessageField(name = "gid")
    public Integer gid;
    @MessageField(name = "c")
    public Integer count;
    @MessageField(name = "t")
    public Integer time;
}
