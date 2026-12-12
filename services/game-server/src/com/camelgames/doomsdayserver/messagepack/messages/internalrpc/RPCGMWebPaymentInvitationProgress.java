package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGMWebPaymentInvitationProgress {

    @MessageAction(action = RPCAction.gmWebPaymentInvitationProgress, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "u_id")
        public Long userId;
    }

    @MessageAction(action = RPCAction.gmWebPaymentInvitationProgress, internal = true)
    public static class Response extends ResponseMessage {
        @MessageField(name = "pr")
        public Integer progress;
    }
}
