package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCheckAlliBattleServerStatus {
    @MessageAction(action = RPCAction.checkAlliBattleServerStatus, internal = true)
    public static class Request extends BaseRequestMessage {
       
    }

    @MessageAction(action = RPCAction.checkAlliBattleServerStatus, internal = true)
    public static class Response extends BaseRequestMessage {
        @MessageField(name = "success")
        public boolean statusOK;
    }

}
