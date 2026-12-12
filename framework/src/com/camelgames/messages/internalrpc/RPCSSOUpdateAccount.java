package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

public class RPCSSOUpdateAccount {
    @MessageAction(action = RPCAction.ssoUpdateAccount)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "user")
        public ViewUserSimple user;

        @MessageField(name = "apn")
        public String apnToken;

        @MessageField(name = "gcm")
        public String gcmToken;
    }
}
