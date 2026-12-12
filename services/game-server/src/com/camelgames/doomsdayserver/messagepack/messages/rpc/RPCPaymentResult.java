package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewPaymentResult;
import com.camelgames.rpc.RPCAction;

public class RPCPaymentResult {

    @MessageAction(action = RPCAction.paymentResult, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "g_order")
        public String gameOrderId;
        @MessageField(name = "pay_c")
        public String payChannel;
        @MessageField(name = "s_order")
        public String sourceOrderId;
        @MessageField(name = "cur_type")
        public String currencyType;
        @MessageField(name = "cur_amount")
        public float currentAmount;
        @MessageField(name = "sign")
        public String sign;
    }

    @MessageAction(action = RPCAction.paymentResult, internal = true)
    public static class Response extends ResponseMessage {
        @MessageField(name = "pay_rs")
        ViewPaymentResult paymentResult;
    }

}
