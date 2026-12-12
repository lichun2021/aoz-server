package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewDebugIOItem extends MessageBase {
    @MessageField(name = "uid")
    public long userId;

    @MessageField(name = "action")
    public String action;

    @MessageField(name = "error")
    public String error;

    @MessageField(name = "ioType")
    public String ioType;

    @MessageField(name = "createTime")
    public String createTime;

    @MessageField(name = "message")
    public String message;
}