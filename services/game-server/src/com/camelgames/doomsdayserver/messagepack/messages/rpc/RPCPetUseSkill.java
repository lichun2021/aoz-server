package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCPetUseSkill {
    
    @MessageAction(action = RPCAction.petUseSkill)
    public static class Request extends RequestMessage {
        @MessageField(name = "id", required = true)
        public long skillId;
        @MessageField(name = "slot", required = true)
        public int slot;
    }
}
