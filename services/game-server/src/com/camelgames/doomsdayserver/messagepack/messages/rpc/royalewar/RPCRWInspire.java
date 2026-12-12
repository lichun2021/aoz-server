package com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCRWInspire {
    @MessageAction(action = RPCAction.rwInspire)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "coin", client = false)
        public Integer coin;
    }

    @MessageAction(action = RPCAction.rwInspire)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inr", client = false)
        public RPCRWInspire.Request innerReq;

        @MessageField(name = "pay", client = false)
        public Integer pay;

        @MessageField(name = "e")
        public List<Integer> effects;

        @MessageField(name = "ci")
        public Boolean canInspire;

        @MessageField(name = "c")
        public Integer cost;
    }
}
