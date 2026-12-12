package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUserFeedBoxAct;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCFeedItemToFeedBoxAct {

    @MessageAction(action = RPCAction.feedItemToFeedBoxAct)
    public static class Request extends RequestMessage {
        @MessageField(name = "item_gid")
        public int itemGid;
        @MessageField(name = "item_count")
        public int itemCount;
    }

    @MessageAction(action = RPCAction.feedItemToFeedBoxAct)
    public static class Response extends ResponseMessage {
        @MessageField(name = "u_act_data")
        public ViewUserFeedBoxAct userActivityDatat;
        @MessageField(name = "exp_times")
        public List<Integer> expTimes;
        @MessageField(name = "level_up_rewards")
        public List<Reward> levelUpRewards;
        @MessageField(name = "left_reward")
        public Reward leftReward;
        @MessageField(name = "random_rewards")
        public List<Reward> randomRewards;

    }
}
