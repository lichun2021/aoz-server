package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGetBindEmailCnt {

    @MessageAction(action = RPCAction.getBindEmailCnt)
    public static class Request extends RequestMessage {
        @MessageField(name = "email_addr")
        public String emailAddr;
        @MessageField(name = "f_server_id")
        public int fromServerId;
    }

    @MessageAction(action = RPCAction.getBindEmailCnt)
    public static class Response extends ResponseMessage {
        @MessageField(name = "cnt")
        public int count;
    }

}
