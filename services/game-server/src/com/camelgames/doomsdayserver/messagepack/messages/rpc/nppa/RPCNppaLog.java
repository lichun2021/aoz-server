package com.camelgames.doomsdayserver.messagepack.messages.rpc.nppa;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCNppaLog {

    @MessageAction(action = RPCAction.nppaLog)
    public static class Request extends CrossRequestMessage {

        @MessageField(name = "logs")
        public String logs = "";

    }

    @MessageAction(action = RPCAction.nppaLog)
    public static class Response extends CrossResponseMessage {

    }

}
