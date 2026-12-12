package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewServerInfo;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

public class RPCSSOGetUserInfoFromIconServer {
    @MessageAction(action = RPCAction.ssoGetUserInfoFromIconServer)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "id")
        public long id;
    }

    @MessageAction(action = RPCAction.ssoGetUserInfoFromIconServer)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "user")
        public ViewUserSimple user;
        @MessageField(name = "server")
        public ViewServerInfo server;
    }

}
