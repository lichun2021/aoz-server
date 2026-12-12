package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSSOCreateNewMonitorUser {
    @MessageAction(action = RPCAction.ssoCreateNewMonitorUser)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "device_id")
        public String deviceId;
        @MessageField(name = "user_id")
        public long userId;
        @MessageField(name = "server_id")
        public int serverId;
    }

    @MessageAction(action = RPCAction.ssoCreateNewMonitorUser)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "au_k")
        public String authKey;
        @MessageField(name = "uid")
        public long userId;
    }
}
