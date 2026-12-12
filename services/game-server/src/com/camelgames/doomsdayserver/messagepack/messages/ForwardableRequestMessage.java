package com.camelgames.doomsdayserver.messagepack.messages;

import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.messages.MessageField;

public class ForwardableRequestMessage extends RequestMessage {
    @MessageField(name = "f_server_id", client = false)
    public Integer fromServerId;

    @MessageField(name = "server_id", order = 0)
    public Integer serverId;

    public boolean isForwardRequest() {
        return fromServerId != null && serverId != null && serverId == ConstantConfig.server_id;
    }

    public boolean needForward() {
        return fromServerId == null && serverId != null && serverId != ConstantConfig.server_id;
    }

}
