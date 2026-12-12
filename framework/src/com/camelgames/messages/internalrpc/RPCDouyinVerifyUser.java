package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCDouyinVerifyUser {

    @MessageAction(action = RPCAction.douyin_verify_user)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "dy_t")
        public String douyinToken;
    }

    @MessageAction(action = RPCAction.douyin_verify_user)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "m")
        public String mobile;
    }

}
