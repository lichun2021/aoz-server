package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCNewLotteryChooseReward {
    @MessageAction(action = RPCAction.newLotteryChooseReward)
    public static class Request extends RequestMessage {
        @MessageField(name = "r_id")
        public int rewardId;
    }

    @MessageAction(action = RPCAction.newLotteryChooseReward)
    public static class Response extends ResponseMessage {
        @MessageField(name = "ch_b", comments = "0是还未选择")
        public Integer bonus;
    }
}
