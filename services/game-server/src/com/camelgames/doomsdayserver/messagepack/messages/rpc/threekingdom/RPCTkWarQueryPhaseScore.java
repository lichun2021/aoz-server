package com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTkWarUserScoreTask;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCTkWarQueryPhaseScore {
    @MessageAction(action = RPCAction.tkWarQueryPhaseScore)
    public static class Request extends CrossRequestMessage {

    }

    @MessageAction(action = RPCAction.tkWarQueryPhaseScore)
    public static class Response extends CrossResponseMessage {
        
        @MessageField(name = "t")
        public List<ViewTkWarUserScoreTask> tasks = Lists.newArrayList();
        
        @MessageField(name = "s")
        public long score;
    }
}
