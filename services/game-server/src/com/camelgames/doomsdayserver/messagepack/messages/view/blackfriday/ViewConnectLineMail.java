package com.camelgames.doomsdayserver.messagepack.messages.view.blackfriday;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewConnectLineMail extends MessageBase {
    @MessageField(name = "r_t", comments = "关联活动的type")
    public int relateType;
}