package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSSOModifyTaiqiUser {
    @MessageAction(action = RPCAction.ssoModifyTaiqiUser)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "id")
        public Long id;
        @MessageField(name = "id2")
        public Long id2;
        @MessageField(name = "type")
        public String type;
        @MessageField(name = "taiqi_id")
        public String taiqiId;
    }
}
