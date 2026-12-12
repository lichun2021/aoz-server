package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTopic;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGetSelfTopic {

    @MessageAction(action = RPCAction.getSelfTopic)
    public static class Request extends RequestMessage {
        @Override
        public boolean isLog() {
            return false;
        }

    }

    @MessageAction(action = RPCAction.getSelfTopic)
    public static class Response extends ResponseMessage {
        @MessageField(name = "t")
        public List<ViewTopic> topics = Lists.newArrayList();
    }

}
