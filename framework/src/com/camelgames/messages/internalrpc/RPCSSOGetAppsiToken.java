package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSSOGetAppsiToken {
    @MessageAction(action = RPCAction.ssoGetAppsiToken)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "uid")
        public long userId;
        @MessageField(name = "ch")
        public String channel;
    }

    @MessageAction(action = RPCAction.ssoGetAppsiToken)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "id_token")
        public String idToken;
    }
}
