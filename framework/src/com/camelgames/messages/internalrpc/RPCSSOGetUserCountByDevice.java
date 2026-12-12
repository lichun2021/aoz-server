package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSSOGetUserCountByDevice {
    @MessageAction(action = RPCAction.ssoUserCountByDevice)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "dev_id")
        public String deviceId;

    }

    @MessageAction(action = RPCAction.ssoUserCountByDevice)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "c")
        public int count;
    }
}
