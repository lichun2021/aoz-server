package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurpriseBoxTask;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCSurpriseBoxNewTakeReward {

    @MessageAction(action = RPCAction.surpriseBoxNewTakeReward)
    public static class Request extends RequestMessage {

        @MessageField(name = "t_id")
        public int taskId;
    }

    @MessageAction(action = RPCAction.surpriseBoxNewTakeReward)
    public static class Response extends ResponseMessage {

        @MessageField(name = "t")
        public List<ViewSurpriseBoxTask> tasks = Lists.newArrayList();

        @MessageField(name = "o_g")
        public boolean openGate;

        @MessageField(name = "p_g")
        public boolean popGate;
    }
}
