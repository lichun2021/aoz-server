package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCDouyinBindUser {
    @MessageAction(action = RPCAction.douyin_bind_user)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "m")
        public String mobile;
        @MessageField(name = "user_id")
        public long userId;
    }

    @MessageAction(action = RPCAction.douyin_bind_user)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "channel_user_id")
        public String channelUserId;
    }
}
