package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCConfirmGdpr {
    @MessageAction(action = RPCAction.confirmGdpr)
    public static class Request extends RequestMessage {
        @MessageField(name = "agr")
        public boolean agree;
    }

    @MessageAction(action = RPCAction.confirmGdpr)
    public static class Response extends ResponseMessage {
        @MessageField(name = "gg")
        public boolean closeClient;
    }

}