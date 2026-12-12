package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSSODestroyIos {
    @MessageAction(action = RPCAction.ssoDestroyIos)
    public static class Request extends BaseRequestMessage {

        @MessageField(name = "destroy_user_id")
        public long destroyUserId;

    }

    @MessageAction(action = RPCAction.ssoDestroyIos)
    public static class Response extends BaseResponseMessage {

        @MessageField(name = "destroy_user_id")
        public long destroyUserId;

    }
}
