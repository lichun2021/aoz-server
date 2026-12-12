package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSSOUpdateReviewPop {

    @MessageAction(action = RPCAction.ssoUpdateReviewPop)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "uid")
        public Long userId;
    }

}
