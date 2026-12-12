package com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyWarUserScoreTask;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCValleyWarRewardPhaseScore {
    @MessageAction(action = RPCAction.valleyWarRewardPhaseScore)
    public static class Request extends RequestMessage {
        @MessageField(name = "p")
        public Integer phase;
    }

    @MessageAction(action = RPCAction.valleyWarRewardPhaseScore)
    public static class Response extends ResponseMessage {

        @MessageField(name = "t")
        public List<ViewValleyWarUserScoreTask> tasks = Lists.newArrayList();
        
        @MessageField(name = "s")
        public long score;
        
        @MessageField(name = "r")
        public List<Reward> rewards;
        
    }
}
