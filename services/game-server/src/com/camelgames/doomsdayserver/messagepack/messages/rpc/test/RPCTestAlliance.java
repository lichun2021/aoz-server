package com.camelgames.doomsdayserver.messagepack.messages.rpc.test;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTestAlliance {

    @MessageAction(action = RPCAction.testAlliance)
    public static class Request extends RequestMessage {
        @MessageField(name = "mtype")
        public String mtype;

        @MessageField(name = "userName")
        public String userName;

        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "level")
        public Integer level;

        @MessageField(name = "xp")
        public Integer xp;

    }

    @MessageAction(action = RPCAction.testAlliance)
    public static class Response extends ResponseMessage {
        @MessageField(name = "message")
        public String message;

        @MessageField(name = "responseList")
        public List<String> responseList;

    }
}
