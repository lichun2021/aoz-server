package com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.survivalwar.ViewSurvivalWarGoal;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCSWQueryStage {

    @MessageAction(action = RPCAction.swQueryStageReward, comments = "地格-查询阶段奖励")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.swQueryStageReward)
    public static class Response extends ResponseMessage {
        @MessageField(name = "g")
        public List<ViewSurvivalWarGoal> goals;
        @MessageField(name = "u_s")
        public Integer userScore;
    }
}
