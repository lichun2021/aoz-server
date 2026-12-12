package com.camelgames.doomsdayserver.sso.messagepack.messages.rpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.internalrpc.BaseRequestMessage;
import com.camelgames.rpc.RPCAction;

@MessageAction
public class RPCVNBanshuCreate {
    @MessageAction(action = RPCAction.ssoVNBanshuCreate)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "name")
        public String name;
        @MessageField(name = "pwd")
        public String password;
        @MessageField(name = "au_k")
        public String authKey;
        @MessageField(name = "ch")
        public String channel;
        @MessageField(name = "em")
        public String email;
        @MessageField(name = "ph")
        public String phone;
    }
}
