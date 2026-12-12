package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCheckStatus {
    @MessageAction(action = RPCAction.checkStatus, internal = true)
    public static class Request extends BaseRequestMessage {
       
    }

    @MessageAction(action = RPCAction.checkStatus, internal = true)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "success")
        public boolean statusOK;
        @MessageField(name = "project")
        public String project;
    }
}
