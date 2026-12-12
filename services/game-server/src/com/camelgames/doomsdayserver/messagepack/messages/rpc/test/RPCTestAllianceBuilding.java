package com.camelgames.doomsdayserver.messagepack.messages.rpc.test;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTestAllianceBuilding {

    @MessageAction(action = RPCAction.testAllianceBuilding)
    public static class Request extends RequestMessage {
        @MessageField(name = "mtype")
        public String mtype;

        @MessageField(name = "x")
        public Integer x;

        @MessageField(name = "y")
        public Integer y;

        @MessageField(name = "power")
        public Integer power;

        @MessageField(name = "hp")
        public Integer hp;
    }

    @MessageAction(action = RPCAction.testAlliance)
    public static class Response extends ResponseMessage {
        @MessageField(name = "message")
        public String message;

        @MessageField(name = "responseList")
        public List<String> responseList;
    }
}
