package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCUserIdCardCheck {
    @MessageAction(action = RPCAction.idCardCheck)
    public static class Request extends RequestMessage {
        @MessageField(name = "idn")
        public String IDNumber;
        @MessageField(name = "name")
        public String name;
    }

    @MessageAction(action = RPCAction.idCardCheck)
    public static class Response extends ResponseMessage {     
        @MessageField(name = "st")
        public int status = 0;
    }
}
