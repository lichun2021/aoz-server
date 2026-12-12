package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCDouyinMobileToUser {
    @MessageAction(action = RPCAction.douyin_mobile_to_user)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "m")
        public String mobile;
    }

    @MessageAction(action = RPCAction.douyin_mobile_to_user)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "uid")
        public String userId;
    }
}
