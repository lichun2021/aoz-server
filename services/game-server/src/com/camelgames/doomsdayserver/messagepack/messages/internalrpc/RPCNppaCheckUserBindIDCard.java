package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCNppaCheckUserBindIDCard {

    @MessageAction(action = RPCAction.nppaCheckUserIdCard,internal = true)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "uid")
        public long userId;
        @MessageField(name = "name")
        public String name;
        
        @MessageField(name = "num")
        public String cardNumber;
    }
    
    @MessageAction(action = RPCAction.nppaCheckUserIdCard,internal = true)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "status")
        public long status;
    }
}
