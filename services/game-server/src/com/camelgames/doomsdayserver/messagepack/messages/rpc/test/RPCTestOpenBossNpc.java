package com.camelgames.doomsdayserver.messagepack.messages.rpc.test;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTestOpenBossNpc {


    @MessageAction(action = RPCAction.testOpenBossNpc, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "x")
        public Integer x;
        
        @MessageField(name = "x")
        public Integer y;
    }

}
