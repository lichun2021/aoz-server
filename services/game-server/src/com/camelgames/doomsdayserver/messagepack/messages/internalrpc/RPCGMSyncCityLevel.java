package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGMSyncCityLevel {

    @MessageAction(action = RPCAction.gmSyncCityLevel, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "uid")
        public Long userId;
    }

    @MessageAction(action = RPCAction.gmSyncCityLevel, internal = true)
    public static class Response extends ResponseMessage {

    }

}
