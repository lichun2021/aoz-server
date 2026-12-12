package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGmVertifyStar {

    @MessageAction(action = RPCAction.gmVertifyStar, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "v_s")
        public Integer vertifyStatus; // 1:审核成功 2:审核失败
        @MessageField(name = "v_u")
        public Long vertifyUser;
    }

    @MessageAction(action = RPCAction.gmVertifyStar, internal = true)
    public static class Response extends ResponseMessage {

    }
}
