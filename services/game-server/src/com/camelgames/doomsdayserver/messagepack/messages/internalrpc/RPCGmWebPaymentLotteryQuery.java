package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGmWebPaymentLotteryQuery {

    @MessageAction(action = RPCAction.gmWebPaymentLotteryQuery, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "u_id")
        public Long userId;
    }

    @MessageAction(action = RPCAction.gmWebPaymentLotteryQuery, internal = true)
    public static class Response extends ResponseMessage {

        @MessageField(name = "j_p", comments = "是否收到大奖")
        public Boolean jackPot;

        @MessageField(name = "l_p", comments = "幸运值")
        public Integer luckPoint;

        @MessageField(name = "l_c", comments = "剩余抽奖次数")
        public Integer leftCount;
    }
}
