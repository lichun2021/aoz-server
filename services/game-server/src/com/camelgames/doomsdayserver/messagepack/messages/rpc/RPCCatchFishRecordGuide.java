package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCatchFishRecordGuide {
    @MessageAction(action = RPCAction.catchFishRecordGuide)
    public static class Request extends RequestMessage {
        @MessageField(name = "g", comments = "目前固定发1")
        public int guide;
    }
}
