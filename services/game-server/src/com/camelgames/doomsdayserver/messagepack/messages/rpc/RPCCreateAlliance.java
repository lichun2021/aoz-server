package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
public class RPCCreateAlliance {

    @MessageAction(action = RPCAction.createAlliance)
    public static class Request extends RequestMessage {
        @MessageField(name = "name")
        public String name;
        @MessageField(name = "s_name")
        public String shortName;
        @MessageField(name = "announce")
        public String announcement;
        @MessageField(name = "flag")
        public String allianceFlag;
    }

    @MessageAction(action = RPCAction.createAlliance)
    public static class Response extends ResponseMessage {
        
    }
}
