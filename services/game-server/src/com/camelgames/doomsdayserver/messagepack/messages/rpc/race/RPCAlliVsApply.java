package com.camelgames.doomsdayserver.messagepack.messages.rpc.race;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAlliVsApply {

    @MessageAction(action = RPCAction.alliVsApply)
    public static class Request extends AlliBattleRequestMessage {
        @MessageField(name = "wid")
        public Long warId;

        @MessageField(name = "aid", client = false)
        public Long allianceId;
        @MessageField(name = "l", client = false)
        public Boolean leader;
        @MessageField(name = "t", client = false)
        public Boolean top10;
        @MessageField(name = "m", client = false)
        public List<Long> members;
    }

    @MessageAction(action = RPCAction.alliVsApply)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "a_s")
        public boolean applySuccess;
        @MessageField(name = "ir", client = false)
        public RPCAlliVsApply.Request innerReq;
    }

}
