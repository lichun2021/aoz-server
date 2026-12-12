package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCget_channel_user_id {
    @MessageAction(action = RPCAction.get_channel_user_id)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "phone")
        public String phone;
    }

    @MessageAction(action = RPCAction.get_channel_user_id)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "channel_user_id")
        public String channel_user_id;
    }
}
