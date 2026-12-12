package com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCRWDebugAddScore {
    @MessageAction(action = RPCAction.rwDebugAddScore)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "score")
        public long score;
    }
}
