package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewServerInfo;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGetRecommendServer {
    @MessageAction(action = RPCAction.getRecommendServer)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.getRecommendServer)
    public static class Response extends ResponseMessage {
        @MessageField(name = "list")
        public List<ViewServerInfo> list = Lists.newArrayList();
    }
}
