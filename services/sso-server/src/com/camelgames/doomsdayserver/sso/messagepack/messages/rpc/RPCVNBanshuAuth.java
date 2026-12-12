package com.camelgames.doomsdayserver.sso.messagepack.messages.rpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.internalrpc.BaseRequestMessage;
import com.camelgames.messages.internalrpc.BaseResponseMessage;
import com.camelgames.rpc.RPCAction;

@MessageAction
public class RPCVNBanshuAuth {
    @MessageAction(action = RPCAction.ssoVNBanshuAuth)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "au_k")
        public String authKey;
    }
    
    @MessageAction(action = RPCAction.ssoVNBanshuAuth)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "name")
        public String name;
    }
}
