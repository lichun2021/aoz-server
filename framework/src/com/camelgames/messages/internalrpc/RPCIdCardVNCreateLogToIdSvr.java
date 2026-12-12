package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCIdCardVNCreateLogToIdSvr {
    
    @MessageAction(action = RPCAction.idCardVNCreateLogToIdSvr)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "uid", required = true)
        public long userId;
        @MessageField(name = "mail", required = true)
        public String mail;
        @MessageField(name = "phone", required = true)
        public String phone;
        @MessageField(name = "appid")
        public String appid;
        @MessageField(name = "appname")
        public String appname;
    }
}
