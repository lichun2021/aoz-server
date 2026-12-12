package com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.royalwar.view.ViewRWUserScoreTask;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCRWRewardPhaseScore {
    @MessageAction(action = RPCAction.rwRewardPhaseScore)
    public static class Request extends RequestMessage {
        @MessageField(name = "p")
        public Integer phase;
    }

    @MessageAction(action = RPCAction.rwRewardPhaseScore)
    public static class Response extends ResponseMessage {

        @MessageField(name = "t")
        public List<ViewRWUserScoreTask> tasks = Lists.newArrayList();

        @MessageField(name = "s")
        public long score;

        @MessageField(name = "r")
        public List<Reward> rewards;

    }
}
