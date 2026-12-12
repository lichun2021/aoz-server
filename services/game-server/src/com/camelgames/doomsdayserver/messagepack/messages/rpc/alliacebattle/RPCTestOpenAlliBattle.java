package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTestOpenAlliBattle {

    @MessageAction(action = RPCAction.testOpenAlliBattle, internal = true)
    public static class Request extends AlliBattleRequestMessage {
        @MessageField(name = "v1")
        public String v1;
        @MessageField(name = "v2")
        public String v2;
        @MessageField(name = "v3")
        public String v3;
        @MessageField(name = "v4")
        public Long v4;
        @MessageField(name = "v5")
        public Long v5;
        @MessageField(name = "v6")
        public Long v6;

    }

    @MessageAction(action = RPCAction.testOpenAlliBattle, internal = true)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "result")
        public String result;
    }

}
