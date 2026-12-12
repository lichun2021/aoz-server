package com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.royalwar.view.ViewRWUserScoreTask;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCRWQueryPhaseScore {

    @MessageAction(action = RPCAction.rwQueryPhaseScore)
    public static class Request extends CrossRequestMessage {

    }

    @MessageAction(action = RPCAction.rwQueryPhaseScore)
    public static class Response extends CrossResponseMessage {

        @MessageField(name = "t")
        public List<ViewRWUserScoreTask> tasks = Lists.newArrayList();

        @MessageField(name = "s")
        public long score;
    }
}
