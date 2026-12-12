package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCRewardDiligenceZcoin {

    @MessageAction(action = RPCAction.rewardDiligenceZcoin)
    public static class Request extends RequestMessage {
        @MessageField(name = "step")
        public int step;
    }

    @MessageAction(action = RPCAction.rewardDiligenceZcoin)
    public static class Response extends ResponseMessage {
        @MessageField(name = "s_s")
        public List<Integer> stepStatus = Lists.newArrayList();
    }

}
