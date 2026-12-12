package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCVNAuthBind {
    
    @MessageAction(action = RPCAction.vnAuthBind)
    public static class Request extends RequestMessage {
        @MessageField(name = "uid")
        public Long userId;
        @MessageField(name = "name")
        public String name;
        @MessageField(name = "pwd")
        public String password;
        @MessageField(name = "em")
        public String email;
        @MessageField(name = "ph")
        public String phone;
    }
}
