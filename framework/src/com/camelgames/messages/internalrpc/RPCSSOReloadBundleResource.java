package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSSOReloadBundleResource {
    @MessageAction(action = RPCAction.ssoReloadBundleResource)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "id")
        public int bundleId;
        @MessageField(name = "up_value")
        public int upValue;
    }

    @MessageAction(action = RPCAction.ssoReloadBundleResource)
    public static class Response extends BaseResponseMessage {
       
    }
}