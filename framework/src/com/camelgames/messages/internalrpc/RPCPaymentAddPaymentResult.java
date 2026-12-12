package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewPaymentResult;
import com.camelgames.rpc.RPCAction;

public class RPCPaymentAddPaymentResult {
    @MessageAction(action = RPCAction.paymentAddPaymentResult)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "pay_rs")
        public ViewPaymentResult paymentResult;
    }
    
    @MessageAction(action = RPCAction.paymentAddPaymentResult)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "status")
        public Integer status;
    }
    
    
}
