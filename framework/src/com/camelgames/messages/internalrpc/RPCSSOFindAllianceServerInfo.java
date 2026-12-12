package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewServerInfo;
import com.camelgames.rpc.RPCAction;

public class RPCSSOFindAllianceServerInfo {
    @MessageAction(action = RPCAction.ssoGetAllianceServerInfo)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "alli_id")
        public long allianceId;
    }

    @MessageAction(action = RPCAction.ssoGetAllianceServerInfo)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "server_info")
        public ViewServerInfo serverInfo;
    }
}
