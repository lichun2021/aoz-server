package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurpriseBoxTask;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCSurpriseBoxQuery {

    @MessageAction(action = RPCAction.surpriseBoxQuery)
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.surpriseBoxQuery)
    public static class Response extends ResponseMessage {

        @MessageField(name = "t")
        public List<ViewSurpriseBoxTask> tasks = Lists.newArrayList();

        @MessageField(name = "o_g")
        public boolean openGate;

        @MessageField(name = "s_r")
        public List<Reward> showReward;
    }
}
