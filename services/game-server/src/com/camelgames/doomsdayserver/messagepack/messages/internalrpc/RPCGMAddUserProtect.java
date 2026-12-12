package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGMAddUserProtect {
    @MessageAction(action = RPCAction.gmAddUserProtect, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "uid")
        public Long userId;

        @MessageField(name = "d", comments = "分钟")
        public int duration;

    }
    @MessageAction(action = RPCAction.gmAddUserProtect, internal = true)
    public static class Response extends ResponseMessage {

    }
}
