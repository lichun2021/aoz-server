package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSSOCreateAlliance {
    @MessageAction(action = RPCAction.ssoCreateAlliance)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "alli_sn")
        public String allianceShortName;
        @MessageField(name = "server_id")
        public int serverId;
    }

    @MessageAction(action = RPCAction.ssoCreateAlliance)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "alli_id")
        public long allianceId;
    }
}
