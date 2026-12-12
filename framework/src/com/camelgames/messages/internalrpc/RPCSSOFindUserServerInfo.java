package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewServerInfo;
import com.camelgames.rpc.RPCAction;

public class RPCSSOFindUserServerInfo {
    @MessageAction(action = RPCAction.ssoGetUserServerInfo)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "uid")
        public long userId;
    }

    @MessageAction(action = RPCAction.ssoGetUserServerInfo)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "server_info")
        public ViewServerInfo serverInfo;
    }
}
