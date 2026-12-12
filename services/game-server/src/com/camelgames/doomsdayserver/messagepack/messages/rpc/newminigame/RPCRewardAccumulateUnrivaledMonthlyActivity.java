package com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.minigame.ViewUnrivaledMonthlyActivityAccumulate;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCRewardAccumulateUnrivaledMonthlyActivity {

    @MessageAction(action = RPCAction.rewardAccumulateUnrivaledMonthlyActivity)
    public static class Request extends RequestMessage {

        @MessageField(name = "r_c")
        public Integer rewardCount;
    }

    @MessageAction(action = RPCAction.rewardAccumulateUnrivaledMonthlyActivity)
    public static class Response extends ResponseMessage {

        @MessageField(name = "s_r")
        public List<Reward> showReward;

        @MessageField(name = "a_s")
        public Integer accumulateScore;

        @MessageField(name = "t_a_l")
        public Integer totalAccumulateScore;

        @MessageField(name = "v_a")
        public List<ViewUnrivaledMonthlyActivityAccumulate> viewAccumulate;

        @MessageField(name = "ts")
        public List<Integer> tips;

        @MessageField(name = "g_p")
        public List<Integer> grandPrix;
    }
}
