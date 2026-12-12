package com.camelgames.doomsdayserver.messagepack.messages.rpc.race;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAlliVsHeartBeat {

    @MessageAction(action = RPCAction.alliVsHeartBeat)
    public static class Request extends AlliBattleRequestMessage {

    }

    @MessageAction(action = RPCAction.alliVsHeartBeat)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "inner_req", client = false)
        public RPCAlliVsHeartBeat.Request innerReq;

        @MessageField(name = "abid")
        public int alliBattleServerId;

    }

}
