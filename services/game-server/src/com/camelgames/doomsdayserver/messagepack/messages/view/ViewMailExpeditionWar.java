package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailExpeditionWar extends MessageBase {

    @MessageField(name = "c")
    public Integer category;

    @MessageField(name = "wt")
    public Integer warType;

    @MessageField(name = "si")
    public Long seasonIdx;

    @MessageField(name = "li")
    public Long looopIdx;

    @MessageField(name = "bi")
    public Long battleIdx;

    @MessageField(name = "s1")
    public String str1;

    @MessageField(name = "s2")
    public String str2;

    @MessageField(name = "s3")
    public String str3;

    @MessageField(name = "s4")
    public String str4;

}
