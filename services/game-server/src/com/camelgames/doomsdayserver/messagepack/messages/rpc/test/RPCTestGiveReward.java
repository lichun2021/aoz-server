package com.camelgames.doomsdayserver.messagepack.messages.rpc.test;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTestGiveReward {

    @MessageAction(action = RPCAction.testGiveReward)
    public static class Request extends RequestMessage {
        @MessageField(name = "user_name")
        public String userName;

        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "selectGid")
        public int selectGid;

        @MessageField(name = "level")
        public int level;

        @MessageField(name = "count")
        public int count;
    }

    @MessageAction(action = RPCAction.testLogin)
    public static class Response extends ResponseMessage {
        @MessageField(name = "message")
        public String message;
    }
}
