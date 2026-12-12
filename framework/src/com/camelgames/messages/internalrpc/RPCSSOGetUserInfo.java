package com.camelgames.messages.internalrpc;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

public class RPCSSOGetUserInfo {
    @MessageAction(action = RPCAction.ssoGetUserInfo)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "ids")
        public List<Long> ids;
    }

    @MessageAction(action = RPCAction.ssoGetUserInfo)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "users")
        public List<ViewUserSimple> users;
    }
}
