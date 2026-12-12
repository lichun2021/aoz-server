package com.camelgames.messages.internalrpc;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSSOCheckServerStatus {
    @MessageAction(action = RPCAction.ssoCheckServerStatus, internal = true)
    public static class Request extends BaseRequestMessage {
       
    }

    @MessageAction(action = RPCAction.ssoCheckServerStatus, internal = true)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "success")
        public boolean statusOK;
        @MessageField(name = "server_succ")
        public boolean serversOk;
        @MessageField(name = "error_servers")
        public String errorServers;

        @MessageField(name = "error_proxys")
        public List<String> errorProxys;

    }
}
