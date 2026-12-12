package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCRewardAccumulateConsume {

    @MessageAction(action = RPCAction.rewardAccumulateConsume)
    public static class Request extends RequestMessage {

        @MessageField(name = "id", comments = "活动id")
        public long activityId;
        
        @MessageField(name = "mojo", comments = "领奖的钻石挡位")
        public int mojo;

    }

    @MessageAction(action = RPCAction.rewardAccumulateConsume)
    public static class Response extends ResponseMessage {
        @MessageField(name = "r", comments = "领取奖励")
        public List<Reward> rewards = Lists.newArrayList();
    }
}
