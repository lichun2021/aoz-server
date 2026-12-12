package com.camelgames.messages.internalrpc;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewServerInfo;
import com.camelgames.rpc.RPCAction;

public class RPCSSOGetSuggestServer {
    @MessageAction(action = RPCAction.ssoGetSuggestServer)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "c")
        public String channel;
        @MessageField(name = "v")
        public String version;
        @MessageField(name = "cou")
        public String countryCode;
    }

    @MessageAction(action = RPCAction.ssoGetSuggestServer)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "server_info")
        public ViewServerInfo serverInfo;
        
        @MessageField(name = "server_list")
        public List<ViewServerInfo> servers;
    }
}