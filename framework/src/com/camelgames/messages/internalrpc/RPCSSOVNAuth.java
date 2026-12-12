package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSSOVNAuth {

    @MessageAction(action = RPCAction.ssoVNAuth)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "au_k")
        public String authKey;
    }

    @MessageAction(action = RPCAction.ssoVNAuth)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "n")
        public String authName;
        @MessageField(name = "v")
        public Boolean verify;
    }
}
