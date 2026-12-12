package com.camelgames.messages.view;

import java.io.Serializable;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewBindChannel extends MessageBase implements Serializable {

    private static final long serialVersionUID = 4995647669992376528L;

    @MessageField(name = "ch")
    public String channel;

    @MessageField(name = "chuid")
    public String channelUserId;


}
