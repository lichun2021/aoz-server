package com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCrossKingdomWarJoin {

    @MessageAction(action = RPCAction.crossKingdomWarJoin)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "x")
        public int x;
        @MessageField(name = "y")
        public int y;
        @MessageField(name = "server_id")
        public int serverId;
        @MessageField(name = "um")
        public Boolean useMojo;
    }

    @MessageAction(action = RPCAction.crossKingdomWarJoin)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inr", client = false)
        public RPCCrossKingdomWarJoin.Request innerReq;
    }

}
