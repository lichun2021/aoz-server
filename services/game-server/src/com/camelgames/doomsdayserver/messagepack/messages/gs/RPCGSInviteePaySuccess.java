package com.camelgames.doomsdayserver.messagepack.messages.gs;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

public class RPCGSInviteePaySuccess {

    @MessageAction(action = RPCAction.gsInviteePaySuccess, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "ir")
        public long inviter;
        @MessageField(name = "ie")
        public ViewUserSimple invitee;
        @MessageField(name = "mo")
        public int mojo;
    }

}
