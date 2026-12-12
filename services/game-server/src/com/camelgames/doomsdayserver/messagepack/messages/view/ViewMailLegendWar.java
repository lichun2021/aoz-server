package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailLegendWar extends MessageBase {

    @MessageField(name = "c")
    public Integer category;

    @MessageField(name = "s1")
    public String str1;

    @MessageField(name = "s2")
    public String str2;

    @MessageField(name = "s3")
    public String str3;

    @MessageField(name = "s4")
    public String str4;

    @MessageField(name = "v1")
    public Long value1;

    @MessageField(name = "v2")
    public Long value2;

    @MessageField(name = "v3")
    public Long value3;

    @MessageField(name = "v4")
    public Long value4;

}
