package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCRecordErrorPayment {
    @MessageAction(action = RPCAction.recordErrorPayment)
    public static class Request extends RequestMessage {
        @MessageField(name = "msg")
        public String msg;
        @MessageField(name = "pid")
        public String productId;

        @MessageField(name = "ps")
        public String purchaseState;

    }
}
