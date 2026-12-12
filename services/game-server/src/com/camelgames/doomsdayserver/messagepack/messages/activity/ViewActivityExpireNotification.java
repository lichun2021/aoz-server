package com.camelgames.doomsdayserver.messagepack.messages.activity;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewActivityExpireNotification extends MessageBase {
    @MessageField(name = "id")
    public int id;

    @MessageField(name = "the")
    public int theme;

    @MessageField(name = "e_t")
    public long endTime;

    @MessageField(name = "te")
    public String expireText;

    @MessageField(name = "ic")
    public String icon;

    @MessageField(name = "jump")
    public int jump;
}
