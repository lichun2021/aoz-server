package com.camelgames.doomsdayserver.sso.messagepack.messages.rpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.internalrpc.BaseRequestMessage;
import com.camelgames.messages.internalrpc.BaseResponseMessage;
import com.camelgames.rpc.RPCAction;
@MessageAction
public class RPCVNBanshuVerify {
    @MessageAction(action = RPCAction.ssoVNBanshuVerify)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "name")
        public String name;
        @MessageField(name = "v")
        public boolean verify;
    }
}
