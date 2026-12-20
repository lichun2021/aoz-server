package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewReceiptResult;
import com.camelgames.rpc.RPCAction;

public class RPCPaymentReceipt {
    public static final int VERSION = 5;
    public static final int READY = 100;
    @MessageAction(action = RPCAction.paymentReceipt)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "capability_probe")
        public Boolean probe;
        @MessageField(name = "payment_version")
        public Integer paymentVersion;
        @MessageField(name = "receipt")
        public String receipt;
        @MessageField(name = "source")
        public String source;
        @MessageField(name = "uid")
        public Long uid;

        @MessageField(name = "sub")
        public boolean isSubscripon = false;
        @MessageField(name = "amount")
        public float amount = 0.0f;

        @Deprecated //为onestore加的，后来发现不需要了
        @MessageField(name = "goid")
        public String gameOrderId;

        @MessageField(name = "channel", comments = "玩家当前的Channel，用于google 3.0以后不传gameOrderId的场景选择正确的支付校验key")
        public String channel;
        @MessageField(name = "ios_transaction_id")
        public String iosTransactionId;
        @MessageField(name = "ios_type", comments = "用来区分cnios 还是 国际服ios, 1:国际ios,2:cnIos,3:越南包")
        public Integer iosType;
    }

    @MessageAction(action = RPCAction.paymentReceipt)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "probe_status")
        public Integer probeStatus;
        @MessageField(name = "payment_version")
        public Integer paymentVersion;
        @MessageField(name = "result")
        public ViewReceiptResult result;
    }
}
