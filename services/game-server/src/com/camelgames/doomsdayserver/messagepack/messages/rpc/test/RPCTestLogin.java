package com.camelgames.doomsdayserver.messagepack.messages.rpc.test;

import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCLogin;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTestLogin {

    @MessageAction(action = RPCAction.testLogin)
    public static class Request extends RPCLogin.Request {
        @MessageField(name = "user_name")
        public String userName;
    }

    @MessageAction(action = RPCAction.testLogin)
    public static class Response extends RPCLogin.Response {
        @MessageField(name = "message")
        public String message;
    }
}
