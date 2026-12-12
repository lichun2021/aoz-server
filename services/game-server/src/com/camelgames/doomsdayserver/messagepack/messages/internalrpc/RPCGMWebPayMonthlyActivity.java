package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGMWebPayMonthlyActivity {

    @MessageAction(action = RPCAction.gmWebPaymentMonthlyActivity, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "u_id")
        public Long userId;

        @MessageField(name = "o_t")
        public Integer opType; // 1：查询 2：领登录奖励
    }

    @MessageAction(action = RPCAction.gmWebPaymentMonthlyActivity, internal = true)
    public static class Response extends ResponseMessage {
        @MessageField(name = "l_r")
        public Boolean loginReward;

        @MessageField(name = "p_r")
        public Boolean purchaseReward;
    }
}
