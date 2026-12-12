package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWorldMission;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCQueryWorldMission {

    @MessageAction(action = RPCAction.queryWorldMission)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.queryWorldMission)
    public static class Response extends ResponseMessage {
        @MessageField(name = "mis")
        public List<ViewWorldMission> missions = Lists.newArrayList();
    }
}
