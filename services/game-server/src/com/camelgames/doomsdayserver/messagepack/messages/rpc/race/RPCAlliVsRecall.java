package com.camelgames.doomsdayserver.messagepack.messages.rpc.race;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAlliVsRecall {

    @MessageAction(action = RPCAction.alliVsRecall)
    public static class Request extends AlliBattleRequestMessage {
        @MessageField(name = "wid")
        public Long warId;
        @MessageField(name = "ida", client = false)
        public Long allianceId;
    }

    @MessageAction(action = RPCAction.alliVsRecall)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "ir", client = false)
        public RPCAlliVsRecall.Request innerReq;
        @MessageField(name = "s_t")
        public Boolean sendTroop;
    }

}
