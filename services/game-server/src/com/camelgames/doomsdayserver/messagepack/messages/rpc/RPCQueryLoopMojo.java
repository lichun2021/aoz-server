package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLoopMojo;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCQueryLoopMojo {

    @MessageAction(action = RPCAction.queryLoopMojo)
    public static class Request extends RequestMessage {
        @MessageField(name = "a")
        public Long activityId;
    }

    @MessageAction(action = RPCAction.queryLoopMojo)
    public static class Response extends ResponseMessage {
        @MessageField(name = "l")
        public List<ViewLoopMojo> list = Lists.newArrayList();
        @MessageField(name = "c")
        public Integer count;
        @MessageField(name = "t")
        public String text;
    }

}
