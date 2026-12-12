package com.camelgames.doomsdayserver.sso.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.internalrpc.BaseRequestMessage;
import com.camelgames.messages.internalrpc.BaseResponseMessage;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

@MessageAction
public class RPCSSOGetIP {
    @MessageAction(action = RPCAction.ssoGetIP)
    public static class Request extends BaseRequestMessage {
    }
    
    @MessageAction(action = RPCAction.ssoGetIP)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "headers")
        public List<String> headers = Lists.newArrayList();
        @MessageField(name = "ip")
        public String ip;
    }
}
