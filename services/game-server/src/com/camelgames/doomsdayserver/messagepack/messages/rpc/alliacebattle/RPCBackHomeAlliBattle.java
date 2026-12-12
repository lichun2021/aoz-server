package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCBackHomeAlliBattle {
    @MessageAction(action = RPCAction.backHomeAlliBattle)
    public static class Request extends AlliBattleRequestMessage {

    }

    @MessageAction(action = RPCAction.backHomeAlliBattle)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "inner_req", client = false)
        public RPCBackHomeAlliBattle.Request innerReq;

        @MessageField(name = "bhm", client = false)
        public Integer backHomeMojo;
    }

}
