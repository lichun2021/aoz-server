package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCheckAlliBattleServerStatus {
    @MessageAction(action = RPCAction.checkAlliBattleServerStatus, internal = true)
    public static class Request extends AlliBattleRequestMessage {
       
    }

    @MessageAction(action = RPCAction.checkAlliBattleServerStatus, internal = true)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "success")
        public boolean statusOK;
        
        
        @MessageField(name = "abid")
        public long alliBattleServerId;
        
        
        @MessageField(name = "error_msg")
        public String errorMsg;
        
    }

}
