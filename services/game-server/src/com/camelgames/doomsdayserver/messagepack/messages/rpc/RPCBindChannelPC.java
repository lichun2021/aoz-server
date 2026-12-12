package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

public class RPCBindChannelPC {
    @MessageAction(action = RPCAction.bindChannlePC)
    public static class Request extends RequestMessage {
        @MessageField(name = "ch")
        public String channel;
    }

    @MessageAction(action = RPCAction.bindChannlePC)
    public static class Response extends ResponseMessage {
        @MessageField(name = "user")
        public ViewUserSimple user;
    }
}
