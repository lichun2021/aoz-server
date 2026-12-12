package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCGetChAuthKeyPC {
    @MessageAction(action = RPCAction.getChAuthKeyPC)
    public static class Request extends RequestMessage {
        @MessageField(name = "ch")
        public String channel;

        @Override
        public boolean isLog() {
            return true;
        }
    }

    @MessageAction(action = RPCAction.getChAuthKeyPC)
    public static class Response extends ResponseMessage {
        @MessageField(name = "users")
        public List<ViewUserSimple> users;
    }
}
