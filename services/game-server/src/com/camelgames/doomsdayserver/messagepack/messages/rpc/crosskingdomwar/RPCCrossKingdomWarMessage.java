package com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCrossKingdomWarMessage {

    @MessageAction(action = RPCAction.crossKingdomWarMessage)
    public static class Request extends RequestMessage {
        @MessageField(name = "m")
        public String message;
        @MessageField(name = "at_uid")
        public Long atUserId;
    }

}
