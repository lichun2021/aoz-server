package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCDouyinPaymentReceipt {
    @MessageAction(action = RPCAction.douyinPaymentReceipt)
    public static class Request extends RequestMessage {
        @MessageField(name = "uid")
        public long userId;
        @MessageField(name = "game_order")
        public String gameOrderId;
        @MessageField(name = "source_order")
        public String sourceOrderId;
        @MessageField(name = "pt")
        public String paymentType;
        @MessageField(name = "currency_amount")
        public double currencyAmount;
        @MessageField(name = "c")
        public String currency;//RMB,USD
        @MessageField(name = "source")
        public String source;//douyin_pay
        @MessageField(name = "sand_box")
        public boolean sandBox;
    }

    @MessageAction(action = RPCAction.douyinPaymentReceipt)
    public static class Response extends ResponseMessage {
        @MessageField(name = "status")
        public int status; //0失败，1成功，2已支付重复订单
    }
}
