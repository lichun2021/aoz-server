package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSSOSetUserName {

    @MessageAction(action = RPCAction.ssoSetUserName)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "uid")
        public Long userId;
        @MessageField(name = "name")
        public String name;
    }

}
