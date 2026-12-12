package com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSTWarLeave {

    @MessageAction(action = RPCAction.STWarLeave)
    public static class Request extends CrossRequestMessage {

    }

    @MessageAction(action = RPCAction.STWarLeave)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inr", client = false)
        public RPCSTWarLeave.Request innerReq;
    }

}
