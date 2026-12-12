package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCPaymentSubscriptionCancel {

    @MessageAction(action = RPCAction.paymentCancelSubscription)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "uid")
        public long userId;
        @MessageField(name = "order")
        public String gameOrderId;
        
    }

    @MessageAction(action = RPCAction.paymentCancelSubscription)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "status")
        public boolean status;
       }

}
