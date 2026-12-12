package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSetIconBox {

    @MessageAction(action = RPCAction.setIconBox)
    public static class Request extends RequestMessage {
        @MessageField(name = "i_b")
        public Integer iconBox;
    }

    @MessageAction(action = RPCAction.setIconBox)
    public static class Response extends ResponseMessage {

    }

}
