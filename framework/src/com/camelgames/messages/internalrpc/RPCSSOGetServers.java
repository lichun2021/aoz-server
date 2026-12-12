package com.camelgames.messages.internalrpc;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewServerInfo;
import com.camelgames.rpc.RPCAction;

public class RPCSSOGetServers {
    @MessageAction(action = RPCAction.ssoGetServers)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "ids")
        public List<Integer> serverIds;
    }

    @MessageAction(action = RPCAction.ssoGetServers)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "servers")
        public List<ViewServerInfo> servers;
    }
}
