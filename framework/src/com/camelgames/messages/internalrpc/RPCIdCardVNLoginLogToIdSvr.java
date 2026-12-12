package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCIdCardVNLoginLogToIdSvr {
    
    @MessageAction(action = RPCAction.idCardVNLoginLogToIdSvr)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "uid", required = true)
        public long userId;
        @MessageField(name = "appid")
        public String appid;
        @MessageField(name = "appname")
        public String appname;
    }
}
