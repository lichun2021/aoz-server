package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGmSetMod {
    @MessageAction(action = RPCAction.gmSetMod, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "u")
        public long userId; // 发件人信息
        
        @MessageField(name = "mod")
        public boolean mod;
    }

}
