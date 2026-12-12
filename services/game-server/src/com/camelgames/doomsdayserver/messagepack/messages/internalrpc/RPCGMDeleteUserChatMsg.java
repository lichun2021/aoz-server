package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGMDeleteUserChatMsg {

    @MessageAction(action = RPCAction.gmDeleteUserChatMsg, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "users")
        public List<Long> users = Lists.newArrayList();
    }

}
