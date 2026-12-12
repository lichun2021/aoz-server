package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGmAddSoldiers {
    @MessageAction(action = RPCAction.gmAddSoldiers, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "soldiers")
        public String soldiers;

    }

}
