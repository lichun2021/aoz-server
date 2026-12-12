package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCancelDelayMarch {

    @MessageAction(action = RPCAction.cancelDelayMarch)
    public static class Request extends RequestMessage {
        @MessageField(name = "troopId", required = true)
        public Long troopId;
    }

}
