package com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewStageReward;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCSWPayScoreReward {
    @MessageAction(action = RPCAction.swPayScoreReward)
    public static class Request extends RequestMessage {
        @MessageField(name = "s")
        public Integer stage;
    }

    @MessageAction(action = RPCAction.swPayScoreReward)
    public static class Response extends ResponseMessage {
        @MessageField(name = "t")
        public List<ViewStageReward> tasks = Lists.newArrayList();
        @MessageField(name = "s")
        public long score;
        @MessageField(name = "r", comments = "领取到的奖励")
        public List<Reward> rewards;
    }
}
