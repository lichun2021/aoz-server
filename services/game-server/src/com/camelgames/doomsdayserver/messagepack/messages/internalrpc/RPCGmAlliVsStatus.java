package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGmAlliVsStatus {

    @MessageAction(action = RPCAction.gmAlliVsStatus, internal = true)
    public static class Request extends RequestMessage {

        @MessageField(name = "war_id")
        public Long warId;

        @MessageField(name = "status")
        public String status;

    }

}
