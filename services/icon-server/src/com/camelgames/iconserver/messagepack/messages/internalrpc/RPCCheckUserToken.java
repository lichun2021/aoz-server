package com.camelgames.iconserver.messagepack.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.internalrpc.BaseRequestMessage;
import com.camelgames.messages.internalrpc.BaseResponseMessage;
import com.camelgames.rpc.RPCAction;

public class RPCCheckUserToken {
    @MessageAction(action = RPCAction.gmCheckUserToken)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "token")
        public String token;

        @MessageField(name = "c_uid")
        public long userId;

        @MessageField(name = "alliId")
        public long allianceId;
    }

    @MessageAction(action = RPCAction.gmCheckUserToken)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "s")
        public boolean state;
    }
}
