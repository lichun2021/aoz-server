package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCIdCardBindToGSSvr {
    @MessageAction(action = RPCAction.idCardBindToGSSvr)
    public static class Request extends RequestMessage {

        @MessageField(name = "status")
        public Integer status;

        @MessageField(name = "pi")
        public String pi;

    }

    @MessageAction(action = RPCAction.idCardBindToGSSvr)
    public static class Response extends ResponseMessage {

    }
}
