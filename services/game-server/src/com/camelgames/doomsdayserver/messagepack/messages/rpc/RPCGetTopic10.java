package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTopic;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGetTopic10 {

    @MessageAction(action = RPCAction.getTopic10)
    public static class Request extends RequestMessage {
        @Override
        public boolean isLog() {
            return true;
        }
    }

    @MessageAction(action = RPCAction.getTopic10)
    public static class Response extends ResponseMessage {
        @MessageField(name = "topics")
        public List<ViewTopic> topics = Lists.newArrayList();
    }

}
