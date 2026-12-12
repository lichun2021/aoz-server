package com.camelgames.messages.view;

import java.io.Serializable;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewWhiteList extends MessageBase implements Serializable {

    private static final long serialVersionUID = 1L;

    @MessageField(name = "id")
    public Long id;

    @MessageField(name = "uid")
    public Long userId;

    @MessageField(name = "nick")
    public String name;

    @MessageField(name = "did")
    public String deviceId;

    @MessageField(name = "ip")
    public String ip;

    @MessageField(name = "st")
    public int status;
}
