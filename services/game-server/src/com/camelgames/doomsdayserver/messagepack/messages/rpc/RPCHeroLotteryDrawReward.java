package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewStageReward;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCHeroLotteryDrawReward {
    @MessageAction(action = RPCAction.heroLotteryDrawReward)
    public static class Request extends RequestMessage {
        @MessageField(name = "s", comments = "第n阶段的奖励")
        public int stage;
    }
    
    @MessageAction(action = RPCAction.heroLotteryDrawReward)
    public static class Response extends ResponseMessage {
        @MessageField(name = "r")
        public List<Reward> rewards;
        @MessageField(name = "s_r", comments = "阶段奖励")
        public List<ViewStageReward> stageRewards;
        @MessageField(name = "curr_s", comments = "当前所处阶段")
        public Integer currentStage;
        @MessageField(name = "tip")
        public boolean tip;
    }
}
