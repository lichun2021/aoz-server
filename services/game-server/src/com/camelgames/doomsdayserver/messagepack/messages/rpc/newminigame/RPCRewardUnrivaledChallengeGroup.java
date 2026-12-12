package com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCRewardUnrivaledChallengeGroup {
    @MessageAction(action = RPCAction.rewardUnrivaledChallengeGroup, comments = "新小游戏领奖")
    public static class Request extends RequestMessage {
        @MessageField(name = "t")
        public int task;
    }

    @MessageAction(action = RPCAction.rewardUnrivaledChallengeGroup)
    public static class Response extends ResponseMessage {

        @MessageField(name = "gre")
        public List<Integer> groupRewarded = Lists.newArrayList();
    }
}
