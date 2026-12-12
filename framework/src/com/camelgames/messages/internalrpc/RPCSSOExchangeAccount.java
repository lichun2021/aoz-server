package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSSOExchangeAccount {
    @MessageAction(action = RPCAction.ssoExchangeAuth)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "id")
        public long id;
        @MessageField(name = "id2")
        public long id2;
    }
}
