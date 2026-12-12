package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCQueryChristmasGift {

    @MessageAction(action = RPCAction.queryChristmasGift)
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.queryChristmasGift)
    public static class Response extends ResponseMessage {
        @MessageField(name = "r")
        public List<Reward> rewards;

        @MessageField(name = "l")
        public Integer level;

        @MessageField(name = "m")
        public Integer max;

        @MessageField(name = "l_r")
        public List<Reward> lockRewards;

        @MessageField(name = "rp")
        public List<Reward> rewardPools;

    }
}
