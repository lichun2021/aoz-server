package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCSSOGetAdjacentServerIds {
    @MessageAction(action = RPCAction.ssoGetAdjacentServerIds)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "server_id")
        public int serverId;
        @MessageField(name = "c")
        public int count;
    }

    @MessageAction(action = RPCAction.ssoGetAdjacentServerIds)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "servers")
        public List<Integer> serverIds;
    }
}
