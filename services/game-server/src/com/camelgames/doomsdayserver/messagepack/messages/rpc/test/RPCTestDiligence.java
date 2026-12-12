package com.camelgames.doomsdayserver.messagepack.messages.rpc.test;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTestDiligence {

    @MessageAction(action = RPCAction.testDiligence)
    public static class Request extends RequestMessage {
        @MessageField(name = "mtype")
        public String mtype;
        
        @MessageField(name = "userId")
        public long userId;
        
        @MessageField(name = "totalDiligence")
        public int totalDiligence;

        @MessageField(name = "type")
        public int type;

        @MessageField(name = "currentNum")
        public int currentNum;
    }

    @MessageAction(action = RPCAction.testDiligence)
    public static class Response extends ResponseMessage {
        @MessageField(name = "message")
        public String message;

        @MessageField(name = "responseList")
        public List<String> responseList;

    }
}
