package com.camelgames.doomsdayserver.messagepack.messages.rpc.test;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTestCycleGroup {

    @MessageAction(action = RPCAction.testCycleGroup)
    public static class Request extends RequestMessage {
        @MessageField(name = "currentState")
        public int currentState;

        @MessageField(name = "changeOrder")
        public int changeOrder;

        @MessageField(name = "openNew")
        public int openNew;

        @MessageField(name = "v1")
        public int v1;

        @MessageField(name = "v2")
        public int v2;

        @MessageField(name = "v3")
        public int v3;

        @MessageField(name = "v4")
        public int v4;

        @MessageField(name = "v5")
        public int v5;
    }

    @MessageAction(action = RPCAction.testCycleGroup)
    public static class Response extends ResponseMessage {
        @MessageField(name = "result")
        public String result;

        @MessageField(name = "resultList")
        public List<String> resultList;

    }
}
