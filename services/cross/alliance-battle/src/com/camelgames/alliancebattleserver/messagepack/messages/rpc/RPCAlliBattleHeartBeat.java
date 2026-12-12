package com.camelgames.alliancebattleserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAlliBattleHeartBeat {

    @MessageAction(action = RPCAction.alliBattleHeartBeat)
    public static class Request extends AlliBattleRequestMessage {

    }

    @MessageAction(action = RPCAction.alliBattleHeartBeat)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "inner_req", client = false)
        public RPCAlliBattleHeartBeat.Request innerReq;

        @MessageField(name = "abid")
        public int alliBattleServerId;

    }

}
