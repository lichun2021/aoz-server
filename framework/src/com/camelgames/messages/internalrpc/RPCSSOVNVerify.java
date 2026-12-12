package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSSOVNVerify {
    @MessageAction(action = RPCAction.ssoVNVerify)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "uid")
        public long userId;
        @MessageField(name = "v")
        public boolean verify;
    }

    @MessageAction(action = RPCAction.ssoVNVerify)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "vs")
        public boolean verifySucc;
    }
}
