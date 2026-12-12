package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCUpdateIDFA {
    @MessageAction(action = RPCAction.updateUserIdfa)
    public static class Request extends RequestMessage {
        @MessageField(name = "idfa")
        public String idfa;
        
        @MessageField(name = "google_id")
        public String googleId;
    }
}
