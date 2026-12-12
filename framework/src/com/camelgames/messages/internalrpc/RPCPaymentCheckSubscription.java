package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewPaymentSubscripon;
import com.camelgames.rpc.RPCAction;

public class RPCPaymentCheckSubscription  {
    @MessageAction(action = RPCAction.paymentCheckSubscription)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "game_order_id")
        public String gameOrderId;
        @MessageField(name = "p_t")
        public String paymentToken;
        @MessageField(name = "uid")
        public Long uid;
        @MessageField(name = "new")
        public boolean isNew;//是否是新购买检查
    }

    @MessageAction(action = RPCAction.paymentCheckSubscription)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "subscripon")
        public ViewPaymentSubscripon paymentSubscripon;
    }
}
