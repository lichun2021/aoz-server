package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGmAddBattlePass {
    @MessageAction(action = RPCAction.gmAddBattlePass, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "uid")
        public List<Long> userIds;
             
        @MessageField(name = "a_id")
        public long activityId;
        
    }
    @MessageAction(action = RPCAction.gmAddBattlePass, internal = true)
    public static class Response extends ResponseMessage {
      
    }
}
