package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.ForwardableRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGsWebPaymentInvitation {

    @MessageAction(action = RPCAction.gsWebPaymentInvitation, internal = true)
    public static class Request extends ForwardableRequestMessage {

        @MessageField(name = "u_id")
        public long userId;

        @MessageField(name = "i_b_u_id")
        public long inviteByUserId;
    }

    @MessageAction(action = RPCAction.gsWebPaymentInvitation, internal = true)
    public static class Response extends ResponseMessage {

    }
}
