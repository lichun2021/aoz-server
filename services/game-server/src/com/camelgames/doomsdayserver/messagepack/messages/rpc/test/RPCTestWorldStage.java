package com.camelgames.doomsdayserver.messagepack.messages.rpc.test;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTestWorldStage {

    @MessageAction(action = RPCAction.testWorldStage)
    public static class Request extends RequestMessage {
        @MessageField(name = "mtype")
        public String mtype;

        @MessageField(name = "stage")
        public int worldStage;

        @MessageField(name = "beginFinishTime")
        public String beginFinishTime;

        @MessageField(name = "forceFinishTime")
        public String forceFinishTime;

        @MessageField(name = "gid")
        public int gid;

        @MessageField(name = "currentNum")
        public long currentNum;
        
        @MessageField(name = "uid")
        public long userId;
    }

    @MessageAction(action = RPCAction.testWorldStage)
    public static class Response extends ResponseMessage {
        @MessageField(name = "message")
        public String message;

        @MessageField(name = "responseList")
        public List<String> responseList;

    }
}
