package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSSOTransferServer {
    @MessageAction(action = RPCAction.ssoTransferServer)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "user_id")
        public long userId;
        @MessageField(name = "f_server_id")
        public int fromServerId;
        @MessageField(name = "t_server_id")
        public int toServerId;
        @MessageField(name = "ip")
        public String ip;
    }

    @MessageAction(action = RPCAction.ssoTransferServer)
    public static class Response extends BaseResponseMessage {
    }
}
