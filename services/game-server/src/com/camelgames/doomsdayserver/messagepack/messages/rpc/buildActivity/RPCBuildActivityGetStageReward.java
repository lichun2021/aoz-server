package com.camelgames.doomsdayserver.messagepack.messages.rpc.buildActivity;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.buildActivity.view.ViewBuildActivityStage;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCBuildActivityGetStageReward {
    @MessageAction(action = RPCAction.buildActivityGetStageReward)
    public static class Request extends RequestMessage {
        @MessageField(name = "s")
        public int score;
    }

    @MessageAction(action = RPCAction.buildActivityGetStageReward)
    public static class Response extends ResponseMessage {
        @MessageField(name = "r")
        public List<Reward> rewards;
        @MessageField(name = "stgs")
        public List<ViewBuildActivityStage> stages;
    }
}
