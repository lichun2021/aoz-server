package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCheckUserToken {
    @MessageAction(action = RPCAction.gmCheckUserToken)
    public static class Request extends RequestMessage {
        @MessageField(name = "token")
        public String token;

        @MessageField(name = "c_uid")
        public long userId;

        @MessageField(name = "alliId")
        public long allianceId;
    }

    @MessageAction(action = RPCAction.gmCheckUserToken)
    public static class Response extends ResponseMessage {
        @MessageField(name = "s")
        public boolean state;
    }
}
