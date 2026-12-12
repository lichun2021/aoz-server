package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSSOVNAuthCreate {

    @MessageAction(action = RPCAction.ssoVNAuthCreate)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "uid")
        public long userId;
        @MessageField(name = "name")
        public String name;
        @MessageField(name = "pwd")
        public String password;
        @MessageField(name = "em")
        public String email;
        @MessageField(name = "ph")
        public String phone;
    }
    
    @MessageAction(action = RPCAction.ssoVNAuthCreate)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "cr_succ")
        public boolean createSucc;
    }
}
