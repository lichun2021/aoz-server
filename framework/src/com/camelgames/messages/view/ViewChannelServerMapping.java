package com.camelgames.messages.view;

import java.io.Serializable;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewChannelServerMapping  extends MessageBase implements Serializable {

    private static final long serialVersionUID = 1L;

    @MessageField(name = "channel")
    public String channel;

    @MessageField(name = "version")
    public String version;

    @MessageField(name = "suggest_server")
    public String suggest_server;

    @MessageField(name = "suggest_id")
    public int suggest_id;

    @MessageField(name = "bundle_id")
    public int bundle_id;

    @MessageField(name = "bundle_url")
    public String bundle_url;
    
}