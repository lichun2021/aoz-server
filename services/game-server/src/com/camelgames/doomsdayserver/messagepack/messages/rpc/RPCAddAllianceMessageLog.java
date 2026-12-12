package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAddAllianceMessageLog {

    @MessageAction(action = RPCAction.addAllianceMessageLog)
    public static class Request extends RequestMessage {
        @MessageField(name = "txt")
        public String text;
    }

}
