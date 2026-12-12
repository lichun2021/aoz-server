package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSSOReviewPop {

    @MessageAction(action = RPCAction.ssoReviewPop)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "uid")
        public long userId;
    }

    @MessageAction(action = RPCAction.ssoReviewPop)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "review_pop")
        public boolean reviewPop;
    }

}
