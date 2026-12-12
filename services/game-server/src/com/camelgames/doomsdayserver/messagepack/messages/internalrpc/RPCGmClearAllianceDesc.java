package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGmClearAllianceDesc {

    @MessageAction(action = RPCAction.gmClearAllianceDesc, internal = true)
    public static class Request extends RequestMessage {

        @MessageField(name = "aid")
        public Long allianceId;// 用户ID

    }

    @MessageAction(action = RPCAction.gmClearAllianceDesc, internal = true)
    public static class Response extends ResponseMessage {

        @MessageField(name = "result")
        public String result;

    }

}
