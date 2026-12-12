package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

public class RPCDouyinQueryUser {
    @MessageAction(action = RPCAction.douyinQueryUser)
    public static class Request extends BaseRequestMessage {

        @MessageField(name = "channel")
        public String channel;

        @MessageField(name = "ch_uid")
        public String channelUId;

        @MessageField(name = "v_code")
        public String verificationCode;

    }

    @MessageAction(action = RPCAction.douyinQueryUser)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "user")
        public ViewUserSimple user;
    }
}
