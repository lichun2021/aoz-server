package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGSCrossWarDeclare {

    @MessageAction(action = RPCAction.gsCrossWarDeclare, internal = true)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "declare_id")
        public Long declareId;
        @MessageField(name = "declare_time")
        public Long declareTime;
        @MessageField(name = "atk_aid")
        public Long attackAllianceId;
        @MessageField(name = "atk_sid")
        public Long attackServerId;
        @MessageField(name = "def_aid")
        public Long defendAllianceId;
        @MessageField(name = "def_sid")
        public Long defendServerId;
    }

}
