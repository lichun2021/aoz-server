package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailWeekCardVip extends MessageBase {

    @MessageField(name = "v1")
    public String value1;

    @MessageField(name = "v2")
    public String value2;

    @MessageField(name = "v3")
    public String value3;

    @MessageField(name = "c")
    public Integer cate;

    @MessageField(name = "v4")
    public String value4;

}
