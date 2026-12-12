package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSubstituteHeroSuperAttribute {
    @MessageAction(action = RPCAction.substituteHeroSuperAttribute)
    public static class Request extends CrossRequestMessage {
        @MessageField(name="h", comments="英雄的gid")
        public Integer heroGid;
    }
    
    @MessageAction(action = RPCAction.substituteHeroSuperAttribute)
    public static class Response extends CrossResponseMessage {
    }
}
