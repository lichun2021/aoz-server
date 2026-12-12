package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCancelMoveAlliBattle {
    @MessageAction(action = RPCAction.cancelMoveAlliBattle)
    public static class Request extends AlliBattleRequestMessage {
        @MessageField(name = "gid")
        public int gid;

        @MessageField(name = "count")
        public int count;

        @MessageField(name = "level")
        public int level;

        @MessageField(name = "mojo")
        public Boolean useMojo;
    }

    @MessageAction(action = RPCAction.cancelMoveAlliBattle)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "inner_req", client = false)
        public RPCCancelMoveAlliBattle.Request innerReq;
    }

}
