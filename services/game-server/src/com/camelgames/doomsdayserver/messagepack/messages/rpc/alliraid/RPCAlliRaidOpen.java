package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliraid;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAlliRaidOpen {

    @MessageAction(action = RPCAction.alliRaidOpen)
    public static class Request extends RequestMessage {
        @MessageField(name = "g")
        public Integer group;
    }

    @MessageAction(action = RPCAction.alliRaidOpen)
    public static class Response extends ResponseMessage {
    }

}
