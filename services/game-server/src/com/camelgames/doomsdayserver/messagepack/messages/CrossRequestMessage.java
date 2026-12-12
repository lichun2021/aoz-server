package com.camelgames.doomsdayserver.messagepack.messages;

import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.messages.MessageField;

public class CrossRequestMessage extends RequestMessage {

    @MessageField(name = "f_server_id", client = false)
    public Integer fromServerId;

    @MessageField(name = "b_server_id", client = false)
    public Integer toServerId;

    @MessageField(name = "user_id", client = false)
    public Long userId;

    @MessageField(name = "msg_uuid", client = false)
    public String msgUUID;

    @MessageField(name = "send_t", client = false)
    public Long sendTimestamp;

    public boolean needCross() {
        return fromServerId != null && fromServerId == ConstantConfig.server_id;
    }

    @Override
    public boolean needTcpForward() {
        return true;
    }

}
