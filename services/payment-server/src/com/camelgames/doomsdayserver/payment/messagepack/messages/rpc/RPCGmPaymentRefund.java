package com.camelgames.doomsdayserver.payment.messagepack.messages.rpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.internalrpc.BaseRequestMessage;
import com.camelgames.messages.internalrpc.BaseResponseMessage;
import com.camelgames.rpc.RPCAction;


public class RPCGmPaymentRefund {

    @MessageAction(action = RPCAction.gmPaymentRefund, internal = true)
    public static class Request extends BaseRequestMessage {

        @MessageField(name = "r_uid")
        public long refundUid;

        @MessageField(name = "r_time")
        public long refundTime;

        @MessageField(name = "r_order")
        public String sourceOrderId;

    }

    @MessageAction(action = RPCAction.gmPaymentRefund, internal = true)
    public static class Response extends BaseResponseMessage {

        @MessageField(name = "p_s", comments = "")
        public String punishStr;

    }

}
