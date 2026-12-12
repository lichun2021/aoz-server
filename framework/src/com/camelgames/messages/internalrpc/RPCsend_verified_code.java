package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCsend_verified_code {
    @MessageAction(action = RPCAction.send_verified_code)
    public static class Request extends BaseRequestMessage {

        @MessageField(name = "channel_user_id")
        public String channel_user_id;

        @MessageField(name = "login_channel")
        public String loginChannel;

        @MessageField(name = "user_id")
        public Long userId;

        @MessageField(name = "code")
        public String code;

    }

    @MessageAction(action = RPCAction.send_verified_code)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "channel_user_id")
        public String channel_user_id;

        @MessageField(name = "code")
        public String code;
    }
}
