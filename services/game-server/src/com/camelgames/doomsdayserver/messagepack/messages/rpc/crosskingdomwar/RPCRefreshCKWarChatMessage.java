package com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewChat;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCRefreshCKWarChatMessage {

    @MessageAction(action = RPCAction.refreshCKWarChatMessage)
    public static class Request extends RequestMessage {
        @MessageField(name = "s")
        public Long startId;
    }

    @MessageAction(action = RPCAction.refreshCKWarChatMessage)
    public static class Response extends ResponseMessage {
        @MessageField(name = "chats")
        public List<ViewChat> chats = Lists.newArrayList();
    }

}
