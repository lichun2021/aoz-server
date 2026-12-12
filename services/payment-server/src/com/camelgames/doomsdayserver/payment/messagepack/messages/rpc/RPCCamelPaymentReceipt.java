package com.camelgames.doomsdayserver.payment.messagepack.messages.rpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.internalrpc.BaseRequestMessage;
import com.camelgames.messages.internalrpc.BaseResponseMessage;
import com.camelgames.rpc.RPCAction;

public class RPCCamelPaymentReceipt {
    @MessageAction(action = RPCAction.camelPaymentReceipt)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "uid")
        public long userId;
        @MessageField(name = "source_order")
        public String sourceOrderId;//璁㈠崟ID
        @MessageField(name = "amount")
        public double amount;//缇庡厓浠锋牸
        @MessageField(name = "currency_amount")
        public double currencyAmount;//濡傛灉rmb鏀粯鏈夊��
        @MessageField(name = "c")
        public String currency;//RMB,USD
        @MessageField(name = "pt")
        public int paymentType;// 鏇磝ml閰嶇疆涓�涓�鑷村��= 50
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
        public int status;//0=success,1=cancel,2=refund锛岃繖閲屽彧澶勭悊0
        @MessageField(name = "record_amount")
        public Double recordAmount;
        @MessageField(name = "i_c")
        public String invitationCode;
    }
    
    @MessageAction(action = RPCAction.camelPaymentReceipt)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "status")
        public int status;//0澶辫触锛�1鎴愬姛锛�2閲嶅璁㈠崟
    }
}
