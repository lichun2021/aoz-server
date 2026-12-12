package com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCrossMineServerUserCount {
    @MessageAction(action = RPCAction.cmServerUserCount)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "c")
        public int count;
    }

    @MessageAction(action = RPCAction.cmServerUserCount)
    public static class Response extends CrossResponseMessage {
    }
}
