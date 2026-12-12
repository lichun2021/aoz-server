package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCrossBattleServerTest {

    @MessageAction(action = RPCAction.crossBattleServerTest)
    public static class Request extends AlliBattleRequestMessage {
        @MessageField(name = "msg")
        public String msg;
    }

    @MessageAction(action = RPCAction.crossBattleServerTest)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "msg")
        public String msg;

        @MessageField(name = "inner_req", client = false)
        public RPCCrossBattleServerTest.Request innerReq;

    }

}
