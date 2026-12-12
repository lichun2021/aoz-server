package com.camelgames.doomsdayserver.messagepack.messages.rpc.test;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTestCreatePaymentOrder {

    @MessageAction(action = RPCAction.testCreateOrder, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "gid")
        public int gid;
        @MessageField(name = "uid")
        public long userId;
    }

    @MessageAction(action = RPCAction.testCreateOrder, internal = true)
    public static class Response extends ResponseMessage {
        @MessageField(name = "g_order")
        public String gameOrderId;
    }

}
