package com.camelgames.messages.internalrpc;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewServerInfo;
import com.camelgames.rpc.RPCAction;

public class RPCLabeGetServersFromSsoServer {
    @MessageAction(action = RPCAction.labaGetServersFromSsoServer)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "server_id")
        public int serverId;
        @MessageField(name = "url")
        public String url;

    }

    @MessageAction(action = RPCAction.labaGetServersFromSsoServer)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "ok")
        public boolean ok;
        @MessageField(name = "servers")
        public List<ViewServerInfo> servers;
    }
}
