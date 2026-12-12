package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSSOCheckUserIdCardStatus {
    @MessageAction(action = RPCAction.ssoCheckUserIdCardStatus)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "clear_alert")
        public Integer clearAlert;
    }

    @MessageAction(action = RPCAction.ssoCheckUserIdCardStatus)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "s")
        public String status;
        
        @MessageField(name = "is_alert")
        public boolean isAlert;
    }
}
