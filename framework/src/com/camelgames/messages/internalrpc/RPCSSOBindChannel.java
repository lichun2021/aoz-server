package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

public class RPCSSOBindChannel {
    @MessageAction(action = RPCAction.ssoBindChannel)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "uid")
        public long userId;
        @MessageField(name = "channel")
        public String channel;
        @MessageField(name = "ch_uid")
        public String channelUId;
    }

    @MessageAction(action = RPCAction.ssoBindChannel)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "user")
        public ViewUserSimple user;
    }
}
