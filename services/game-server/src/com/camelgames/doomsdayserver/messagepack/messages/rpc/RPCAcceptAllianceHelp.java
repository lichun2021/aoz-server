package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewHelpRequest;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAcceptAllianceHelp {
    @MessageAction(action = RPCAction.acceptHelpRequest)
    public static class Response extends ResponseMessage {
        @MessageField(name = "help_r")
        public ViewHelpRequest helpRequest;
    }
}
