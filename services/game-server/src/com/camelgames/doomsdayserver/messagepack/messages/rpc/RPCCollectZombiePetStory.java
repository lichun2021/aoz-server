package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCollectZombiePetStory {
    @MessageAction(action = RPCAction.collectZombiePetStory)
    public static class Request extends RequestMessage {
        @MessageField(name = "gid", required = true)
        public Integer gid;//petGid
        
        @MessageField(name = "c_gid")
        public Integer collectGid;
        
    }
}
