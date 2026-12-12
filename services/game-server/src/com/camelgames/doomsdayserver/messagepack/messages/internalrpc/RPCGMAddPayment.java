package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewPaymentResult;
import com.camelgames.rpc.RPCAction;

public class RPCGMAddPayment {
    @MessageAction(action = RPCAction.gmAddPayment, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "server_id")
        public Integer serverId;
        @MessageField(name = "source_order_id")
        public String sourceOrderId;
        @MessageField(name = "game_order_id")
        public String gameOrderId;
        @MessageField(name = "gid")
        public Integer gid;
        @MessageField(name = "amount")
        public Float currencyAmount;
        @MessageField(name = "user_id")
        public Long userId;
        @MessageField(name = "source")
        public String source;
        @MessageField(name = "sign")
        public String sign;
    }
    @MessageAction(action = RPCAction.gmAddPayment, internal = true)
    public static class Response extends ResponseMessage {
        @MessageField(name = "pay_rs")
        public ViewPaymentResult paymentResult;
        @MessageField(name = "status")
        public int status; // 2订单已完成，1订单不存在
        @MessageField(name = "message")
        public String message;
    }
}
