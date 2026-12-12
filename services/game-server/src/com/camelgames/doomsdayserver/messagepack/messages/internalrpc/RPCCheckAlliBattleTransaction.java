package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCheckAlliBattleTransaction {
    @MessageAction(action = RPCAction.checkAlliBattleTrans, internal = true)
    public static class Request extends AlliBattleRequestMessage {
        @MessageField(name = "ch_tid", required = true)
        public long checkTransactionId;
    }
    
    
    
    
    
}
