package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCFinishAlliBattle {

    @MessageAction(action = RPCAction.finishAlliBattle)
    public static class Request extends AlliBattleRequestMessage {

    }

    @MessageAction(action = RPCAction.finishAlliBattle)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "s")
        public Long warId;
        
        @MessageField(name = "inner_req", client = false)
        public RPCFinishAlliBattle.Request innerReq;
    }

}
