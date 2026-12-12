package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewServerInfo;
import com.camelgames.rpc.RPCAction;

public class RPCGetAllServerList {
    @MessageAction(action = RPCAction.getAllServerList)
    public static class Request extends RequestMessage {
        @Override
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.getAllServerList)
    public static class Response extends ResponseMessage {
        @MessageField(name = "servers")
        public List<ViewServerInfo> servers;
    }
}
