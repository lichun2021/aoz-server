package com.camelgames.doomsdayserver.messagepack.messages.rpc.test;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTestRecruitHero {

    @MessageAction(action = RPCAction.testRecruitHero)
    public static class Request extends RequestMessage {
        @MessageField(name = "mtype")
        public String mtype;

        @MessageField(name = "userName")
        public String userName;

        @MessageField(name = "dailyFreeCommonCount")
        public Integer dailyFreeCommonCount;

        @MessageField(name = "totalCommonCount")
        public Integer totalCommonCount;

        @MessageField(name = "totalSeniorCount")
        public Integer totalSeniorCount;

        @MessageField(name = "paramC")
        public Integer paramC;

        @MessageField(name = "paramD")
        public Integer paramD;

        @MessageField(name = "paramE")
        public Integer paramE;

        @MessageField(name = "count")
        public Integer count;

        @MessageField(name = "recruitType")
        public String recruitType;
    }

    @MessageAction(action = RPCAction.testRecruitHero)
    public static class Response extends ResponseMessage {
        @MessageField(name = "message")
        public String message;

        @MessageField(name = "responseList")
        public List<String> responseList;

    }
}
