package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityRankReward;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityScorePoint;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCQuerySlaughterCarnivalRules {

    @MessageAction(action = RPCAction.querySlaughterCarnivalRules)
    public static class Request extends RequestMessage {
        @MessageField(name = "id", required = true)
        public Long id;
    }

    @MessageAction(action = RPCAction.querySlaughterCarnivalRules)
    public static class Response extends ResponseMessage {
        @MessageField(name = "r_rwd")
        public List<ActivityRankReward> rankRewards = Lists.newArrayList(); // 排名奖励

        @MessageField(name = "points")
        public List<ActivityScorePoint> scorePoints = Lists.newArrayList(); // 奖励
    }
}
