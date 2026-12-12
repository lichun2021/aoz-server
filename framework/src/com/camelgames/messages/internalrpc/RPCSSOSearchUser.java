package com.camelgames.messages.internalrpc;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

public class RPCSSOSearchUser {
    @MessageAction(action = RPCAction.ssoSearchUser)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "s_key")
        public String searchKey;
        @MessageField(name = "start")
        public int startNum;
    }

    @MessageAction(action = RPCAction.ssoSearchUser)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "users")
        public List<ViewUserSimple> userList;
    }
}
