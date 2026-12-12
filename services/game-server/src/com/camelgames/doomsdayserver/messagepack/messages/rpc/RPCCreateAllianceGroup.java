package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCreateAllianceGroup {

    @MessageAction(action = RPCAction.createAllianceGroup)
    public static class Request extends RequestMessage {
        @MessageField(name = "name")
        public String name;
        @MessageField(name = "users")
        public List<Long> users;
    }

    @MessageAction(action = RPCAction.createAllianceGroup)
    public static class Response extends ResponseMessage {

        @MessageField(name = "id")
        public Long id;

        @MessageField(name = "name")
        public String name;

        @MessageField(name = "create_time")
        public int createTime; // 创建时间

        @MessageField(name = "create_u")
        public String createUser;

        @MessageField(name = "join_u")
        public String joinUser;
    }

}
