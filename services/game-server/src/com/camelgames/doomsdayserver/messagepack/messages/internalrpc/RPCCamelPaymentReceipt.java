package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCamelPaymentReceipt {
    @MessageAction(action = RPCAction.camelPaymentReceipt)
    public static class Request extends RequestMessage {
        @MessageField(name = "uid")
        public long userId;
        @MessageField(name = "source_order")
        public String sourceOrderId;//订单ID
        @MessageField(name = "amount")
        public double amount;//美元价格
        @MessageField(name = "currency_amount")
        public double currencyAmount;//如果rmb支付有值
        @MessageField(name = "c")
        public String currency;//RMB,USD
        @MessageField(name = "pt")
        public int paymentType;// 更xml配置一一致值= 50
        @MessageField(name = "gid")
        public int gId;
        @MessageField(name = "t")
        public long timestamp;
        @MessageField(name = "flame")
        public long flame;
        @MessageField(name = "free_flame")
        public long freeFlame;
        @MessageField(name = "source")
        public String source;//camel_pay
        @MessageField(name = "sand_box")
        public boolean sandBox;
        @MessageField(name = "status")
        public int status;//0=success,1=cancel,2=refund，这里只处理0
        @MessageField(name = "record_amount")
        public Double recordAmount;
        @MessageField(name = "i_c")
        public String invitationCode;
    }

    @MessageAction(action = RPCAction.camelPaymentReceipt)
    public static class Response extends ResponseMessage {
        @MessageField(name = "status")
        public int status;//0失败，1成功，2已支付重复订单
    }
}
