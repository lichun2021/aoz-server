package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCVnUPayToGame {
    @MessageAction(action = RPCAction.vnUPayToGame)
    public static class Request extends RequestMessage {
        @MessageField(name = "uid")
        public long userId;
        @MessageField(name = "tid")
        public String traceId;
        @MessageField(name = "merchant")
        public String merchant;
        @MessageField(name = "soid")
        public String orderId;
        @MessageField(name = "amount")
        public Double amount;
        @MessageField(name = "vn_amount")
        public double vnAmount;
        @MessageField(name = "c")
        public String currency;
        @MessageField(name = "pt")
        public String paymentType;
        @MessageField(name = "gid")
        public int gId;
        @MessageField(name = "t")
        public long timestamp;
        @MessageField(name = "key")
        public String key;
        @MessageField(name = "sign")
        public String sign;
        @MessageField(name = "source")
        public String source;
        @MessageField(name = "sand_box")
        public boolean sandBox;
        @MessageField(name = "rate")
        public Double rate;
    }

    @MessageAction(action = RPCAction.vnUPayToGame)
    public static class Response extends ResponseMessage {
        @MessageField(name = "status")
        public int status;//0失败，1成功，2已支付
    }


}
