package com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCrossKingdomWarJump {
    @MessageAction(action = RPCAction.crossKingdomJumpServer)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "war")
        public long warId;

        @MessageField(name = "x")
        public int x;

        @MessageField(name = "y")
        public int y;

    }

    @MessageAction(action = RPCAction.crossKingdomJumpServer)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inr", client = false)
        public RPCCrossKingdomWarJump.Request innerReq;
    }
}
