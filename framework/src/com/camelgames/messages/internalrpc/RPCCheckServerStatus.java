package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
public class RPCCheckServerStatus {
    @MessageAction(action = RPCAction.checkServerStatus, internal = true)
    public static class Request extends BaseRequestMessage {
       
    }

    @MessageAction(action = RPCAction.checkServerStatus, internal = true)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "success")
        public boolean statusOK;
        @MessageField(name = "gsid")
        public Integer gameServerId;
    }
}
