package com.camelgames.doomsdayserver.sso.messagepack.messages.rpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.internalrpc.BaseRequestMessage;
import com.camelgames.messages.internalrpc.BaseResponseMessage;
import com.camelgames.rpc.RPCAction;
@MessageAction
public class RPCVNBanshuLogin {
    @MessageAction(action = RPCAction.ssoVNBanshuLogin)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "name")
        public String name;
        @MessageField(name = "pwd")
        public String password;
        @MessageField(name = "ch")
        public String channel;
    }
    
    @MessageAction(action = RPCAction.ssoVNBanshuLogin)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "v")
        public boolean verify;
        @MessageField(name = "au_k")
        public String authKey;
        @MessageField(name = "em")
        public String email;
        @MessageField(name = "ph")
        public String phone;
    }
}
