package com.camelgames.doomsdayserver.messagepack.messages.rpc.race;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAlliVsKick {

    @MessageAction(action = RPCAction.alliVsKick)
    public static class Request extends AlliBattleRequestMessage {
        @MessageField(name = "wid")
        public Long warId;
        @MessageField(name = "kid")
        public Long kickUserId;
        @MessageField(name = "aid", client = false)
        public Long allianceId;
        @MessageField(name = "l", client = false)
        public Boolean leader;
    }

    @MessageAction(action = RPCAction.alliVsKick)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "ir", client = false)
        public RPCAlliVsKick.Request innerReq;

        @MessageField(name = "wi", client = false)
        public Integer warIndex;

        @MessageField(name = "wg", client = false)
        public Integer warGroup;

        @MessageField(name = "min_s", client = false)
        public Integer minServer;

        @MessageField(name = "max_s", client = false)
        public Integer maxServer;
    }

}
