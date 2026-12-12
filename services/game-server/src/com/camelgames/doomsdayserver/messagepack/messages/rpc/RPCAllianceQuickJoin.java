package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAllianceQuickJoin {
    @MessageAction(action = RPCAction.allianceQuickJoin)
    public static class Request extends RequestMessage {
        
        @MessageField(name = "aid")
        public long allianceId;
        
    }
}
