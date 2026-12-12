package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRemKillDetail;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCQueryRemKillDetails {

    @MessageAction(action = RPCAction.queryRemKillDetails)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.queryRemKillDetails)
    public static class Response extends ResponseMessage {
        @MessageField(name = "l")
        public Integer left;
        @MessageField(name = "m")
        public Integer max;
        @MessageField(name = "d")
        public List<ViewRemKillDetail> data = Lists.newArrayList();
    }

}
