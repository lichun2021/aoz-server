package com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCrossKingdomWarMessageShare {

    @MessageAction(action = RPCAction.crossKingdomWarMessageShare)
    public static class Request extends RequestMessage {
        @MessageField(name = "mid")
        public long mailId;
    }

}
