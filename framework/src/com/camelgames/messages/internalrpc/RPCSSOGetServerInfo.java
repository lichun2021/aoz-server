package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewServerInfo;
import com.camelgames.rpc.RPCAction;

public class RPCSSOGetServerInfo {
    @MessageAction(action = RPCAction.ssoGetServerInfo)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "server_id")
        public int serverId;
    }

    @MessageAction(action = RPCAction.ssoGetServerInfo)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "server_info")
        public ViewServerInfo serverInfo;
    }
}
