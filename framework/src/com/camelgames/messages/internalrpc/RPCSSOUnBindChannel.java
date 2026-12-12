package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

public class RPCSSOUnBindChannel {

    @MessageAction(action = RPCAction.ssoUnbinkChannel)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "uid")
        public long userId;
        @MessageField(name = "ch")
        public String channelName;

    }

    @MessageAction(action = RPCAction.ssoUnbinkChannel)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "user")
        public ViewUserSimple user;
    }
}
