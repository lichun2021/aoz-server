package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCGmWebPaymentLotteryDraw {

    @MessageAction(action = RPCAction.gmWebPaymentLotteryDraw, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "u_id")
        public Long userId;

        @MessageField(name = "te")
        public Boolean ten;
    }

    @MessageAction(action = RPCAction.gmWebPaymentLotteryDraw, internal = true)
    public static class Response extends ResponseMessage {
        @MessageField(name = "j_p", comments = "是否收到大奖")
        public Boolean jackPot;

        @MessageField(name = "l_p", comments = "幸运值")
        public Integer luckPoint;

        @MessageField(name = "l_c", comments = "剩余抽奖次数")
        public Integer leftCount;

        @MessageField(name = "r")
        public List<Reward> rewards = Lists.newArrayList();
    }
}
