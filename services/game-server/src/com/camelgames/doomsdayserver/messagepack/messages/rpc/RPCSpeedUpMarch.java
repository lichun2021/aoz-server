package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSpeedUpMarch {

    @MessageAction(action = RPCAction.speedUpMarch)
    public static class Request extends RequestMessage {
        @MessageField(name = "tid", required = true)
        public Long troopId;
        @MessageField(name = "gid", required = true)
        public Integer gid;
        @MessageField(name = "level", required = true)
        public Integer level;
    }

}
