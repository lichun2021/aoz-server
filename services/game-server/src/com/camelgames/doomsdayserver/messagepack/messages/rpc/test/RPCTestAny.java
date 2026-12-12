package com.camelgames.doomsdayserver.messagepack.messages.rpc.test;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCTestAny {

    @MessageAction(action = RPCAction.testAny, internal = true)
    public static class Request extends AlliBattleRequestMessage {
        @MessageField(name = "v1")
        public String v1;
        @MessageField(name = "v2")
        public String v2;
        @MessageField(name = "v3")
        public String v3;
        @MessageField(name = "v4")
        public Long v4;
        @MessageField(name = "v5")
        public Long v5;
        @MessageField(name = "v6")
        public Long v6;
        @MessageField(name = "v7")
        public Long v7;
        @MessageField(name = "v8")
        public String v8;
        @MessageField(name = "v9")
        public String v9;
        @MessageField(name = "v10")
        public String v10;
        @MessageField(name = "v11")
        public String v11;
        @MessageField(name = "v12")
        public String v12;
        @MessageField(name = "v13")
        public String v13;
        @MessageField(name = "v14")
        public String v14;

    }
    @MessageAction(action = RPCAction.testAny, internal = true)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "result")
        public String result;

        @MessageField(name = "resultList")
        public List<String> resultList = Lists.newArrayList();

        @MessageField(name = "fightResponse")
        public String fightResponse;
        
        @MessageField(name = "fightRequest")        
        public String fightRequest;

        @MessageField(name = "fightResponseJava")
        public String fightResponseJava;

        @MessageField(name = "fightRequestMsg")
        public Object fightRequestMessage;

        @MessageField(name = "fightResponseMsg")
        public Object fightResponseMessage;

        @MessageField(name = "fightResponseJavaMsg")
        public Object fightResponseJavaMessage;

    }
}
