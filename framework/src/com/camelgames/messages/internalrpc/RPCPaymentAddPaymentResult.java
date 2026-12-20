package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewPaymentResult;
import com.camelgames.rpc.RPCAction;

public class RPCPaymentAddPaymentResult {
    public static final int VERSION = 5;
    public static final int READY = 100;
    @MessageAction(action = RPCAction.paymentAddPaymentResult)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "capability_probe")
        public Boolean probe;
        @MessageField(name = "payment_version")
        public Integer paymentVersion;
        @MessageField(name = "pay_rs")
        public ViewPaymentResult paymentResult;
    }
    
    @MessageAction(action = RPCAction.paymentAddPaymentResult)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "payment_version")
        public Integer paymentVersion;
        @MessageField(name = "status")
        public Integer status;
    }
    
    
}
