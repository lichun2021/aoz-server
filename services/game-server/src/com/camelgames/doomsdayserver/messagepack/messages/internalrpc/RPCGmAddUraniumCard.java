package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCGmAddUraniumCard {
    @MessageAction(action = RPCAction.gmAddUraniumCard, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "uid")
        public List<Long> userIds;

    }
    @MessageAction(action = RPCAction.gmAddUraniumCard, internal = true)
    public static class Response extends ResponseMessage {

    }
}
