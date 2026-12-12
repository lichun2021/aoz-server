package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewNotice extends MessageBase {
    @MessageField(name = "id")
    public Integer id;
    @MessageField(name = "t")
    public String title;
    @MessageField(name = "c")
    public String content;
    @MessageField(name = "ise")
    public Boolean isSlient = false;
}
