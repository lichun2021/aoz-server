package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGmPaymentRefund {

    @MessageAction(action = RPCAction.gmPaymentRefund, internal = true)
    public static class Request extends RequestMessage {

        @MessageField(name = "r_uid")
        public long refundUid;

        @MessageField(name = "r_time")
        public long refundTime;

        @MessageField(name = "r_order")
        public String sourceOrderId;

    }

    @MessageAction(action = RPCAction.gmPaymentRefund, internal = true)
    public static class Response extends ResponseMessage {

        @MessageField(name = "p_s", comments = "")
        public String punishStr;

    }

}
