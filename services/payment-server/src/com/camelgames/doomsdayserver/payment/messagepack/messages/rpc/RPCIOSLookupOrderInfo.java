package com.camelgames.doomsdayserver.payment.messagepack.messages.rpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.internalrpc.BaseRequestMessage;
import com.camelgames.messages.internalrpc.BaseResponseMessage;
import com.camelgames.rpc.RPCAction;

public class RPCIOSLookupOrderInfo {
    @MessageAction(action = RPCAction.iosLookupOrderInfo, internal = true)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "client_order_id")
        public String clientOrderId;//手机appstore看到的订单ID

    }

    @MessageAction(action = RPCAction.iosLookupOrderInfo, internal = true)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "transactions")
        public String transactions;
    }
}
