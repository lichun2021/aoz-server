package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCPetChange {
    @MessageAction(action = RPCAction.petChange)
    public static class Request extends RequestMessage {
        @MessageField(name = "t", required = true)
        public int type;
    }
  
}
