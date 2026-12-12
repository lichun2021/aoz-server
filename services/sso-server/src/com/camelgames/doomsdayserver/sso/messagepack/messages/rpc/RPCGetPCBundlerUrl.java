package com.camelgames.doomsdayserver.sso.messagepack.messages.rpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.internalrpc.BaseRequestMessage;
import com.camelgames.messages.internalrpc.BaseResponseMessage;
import com.camelgames.rpc.RPCAction;

public class RPCGetPCBundlerUrl {
    @MessageAction(action = RPCAction.ssoGetPCBundleUrl)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "r")
        public String region;
    }

    @MessageAction(action = RPCAction.ssoGetPCBundleUrl)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "url")
        public String url;
        @MessageField(name = "size")
        public long size;
    }
}
