package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCrossWarDeclare {

    @MessageAction(action = RPCAction.crossWarDeclare)
    public static class Request extends AlliBattleRequestMessage {
        @MessageField(name = "alliance_id")
        public Long allianceId;
        @MessageField(name = "d_time")
        public Integer declearTime;

        @MessageField(name = "is_al", client = false)
        public boolean isAllianceLeader;
    }

    @MessageAction(action = RPCAction.crossWarDeclare)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "inner_req", client = false)
        public RPCCrossWarDeclare.Request innerReq;
    }

}
