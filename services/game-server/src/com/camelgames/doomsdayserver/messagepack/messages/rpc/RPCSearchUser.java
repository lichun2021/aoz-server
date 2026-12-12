package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

public class RPCSearchUser {
    @MessageAction(action = RPCAction.searchUser)
    public static class Request extends RequestMessage {
        @MessageField(name = "s_key")
        public String searchKey;
        @MessageField(name = "start")
        public int startNum;
    }

    @MessageAction(action = RPCAction.searchUser)
    public static class Response extends ResponseMessage {
        @MessageField(name = "users")
        public List<ViewUserSimple> userList;
    }
}
