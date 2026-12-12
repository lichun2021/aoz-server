package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCUnWatchAlliBattle {
    @MessageAction(action = RPCAction.unWatchAlliBattle)
    public static class Request extends AlliBattleRequestMessage {
        @MessageField(name = "nid", required = true)
        public int confNodeIndex;

    }

    @MessageAction(action = RPCAction.unWatchAlliBattle)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "inner_req", client = false)
        public RPCUnWatchAlliBattle.Request innerReq;
    }

}
