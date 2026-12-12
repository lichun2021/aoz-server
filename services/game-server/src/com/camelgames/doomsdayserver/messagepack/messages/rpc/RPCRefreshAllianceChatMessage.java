package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewChat;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCRefreshAllianceChatMessage {

    @MessageAction(action = RPCAction.refreshAllianceChatMessage)
    public static class Request extends RequestMessage {
        @MessageField(name = "s")
        public Long startId;

        @MessageField(name = "o")
        public Boolean older;
    }

    @MessageAction(action = RPCAction.refreshAllianceChatMessage)
    public static class Response extends ResponseMessage {
        @MessageField(name = "chats")
        public List<ViewChat> chats = Lists.newArrayList();
    }

}
