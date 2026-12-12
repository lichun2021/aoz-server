package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGetAllianceHieronStatus {

    @MessageAction(action = RPCAction.getAlliHieronStatus)
    public static class Request extends RequestMessage {        
    }

    @MessageAction(action = RPCAction.getAlliHieronStatus)
    public static class Response extends ResponseMessage {
        @MessageField(name = "s")
        public int status;//0未创建,1已创建,2收起
    }
}
