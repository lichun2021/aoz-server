package com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTkWarUserScoreTask;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCTkWarRewardPhaseScore {
    @MessageAction(action = RPCAction.tkWarRewardPhaseScore)
    public static class Request extends RequestMessage {
        @MessageField(name = "p")
        public Integer phase;
    }

    @MessageAction(action = RPCAction.tkWarRewardPhaseScore)
    public static class Response extends ResponseMessage {

        @MessageField(name = "t")
        public List<ViewTkWarUserScoreTask> tasks = Lists.newArrayList();
        
        @MessageField(name = "s")
        public long score;
        
        @MessageField(name = "r")
        public List<Reward> rewards;
        
    }
}
