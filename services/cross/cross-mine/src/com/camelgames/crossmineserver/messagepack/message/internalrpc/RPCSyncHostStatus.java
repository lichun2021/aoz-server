package com.camelgames.crossmineserver.messagepack.message.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSyncHostStatus {
    @MessageAction(action = RPCAction.syncHostStatus, internal = true)
    public static class Request extends CrossRequestMessage {
    }

    @MessageAction(action = RPCAction.syncHostStatus, internal = true)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "success")
        public boolean statusOK;
    }

}
