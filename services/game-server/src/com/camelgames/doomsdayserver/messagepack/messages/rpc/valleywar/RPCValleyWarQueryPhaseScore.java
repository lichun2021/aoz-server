package com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyWarUserScoreTask;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCValleyWarQueryPhaseScore {
    @MessageAction(action = RPCAction.valleyWarQueryPhaseScore)
    public static class Request extends CrossRequestMessage {

    }

    @MessageAction(action = RPCAction.valleyWarQueryPhaseScore)
    public static class Response extends CrossResponseMessage {
        
        @MessageField(name = "t")
        public List<ViewValleyWarUserScoreTask> tasks = Lists.newArrayList();
        
        @MessageField(name = "s")
        public long score;
    }
}
