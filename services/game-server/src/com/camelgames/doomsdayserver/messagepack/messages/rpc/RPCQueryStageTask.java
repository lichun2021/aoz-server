package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewStageTask;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCQueryStageTask {

    @MessageAction(action = RPCAction.queryStageTask)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.queryStageTask)
    public static class Response extends ResponseMessage {

        @MessageField(name = "g")
        public Integer groupId;

        @MessageField(name = "t")
        public List<ViewStageTask> tasks = Lists.newArrayList();

        @MessageField(name = "gr")
        public List<Reward> groupRewards = Lists.newArrayList();

        @MessageField(name = "gf")
        public boolean groupFinish;

        @MessageField(name = "ul")
        public int unlockLevel;
    }

}
