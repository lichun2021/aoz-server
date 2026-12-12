package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTransferAlliBattle {
    @MessageAction(action = RPCAction.TransferAlliBattle)
    public static class Request extends AlliBattleRequestMessage {
        @MessageField(name = "to_n")
        public Integer toNodeConfIndex;
    }
    
    @MessageAction(action = RPCAction.TransferAlliBattle)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "inner_req", client = false)
        public RPCMoveAlliBattle.Request innerReq;
    }
    
}
