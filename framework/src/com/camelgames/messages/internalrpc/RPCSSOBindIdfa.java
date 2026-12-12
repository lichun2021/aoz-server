package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSSOBindIdfa {
    @MessageAction(action = RPCAction.ssoBindIdfa)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "uid")
        public long userId;
        @MessageField(name = "idfa")
        public String idfa;
     }

    @MessageAction(action = RPCAction.ssoBindIdfa)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "is_bind")
        public boolean isBind;
    }
}
