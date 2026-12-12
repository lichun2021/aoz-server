package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewServerInfo;
import com.camelgames.rpc.RPCAction;

public class RPCSSOChangeServerKingInfo {

    @MessageAction(action = RPCAction.ssoChangeServerKingInfo)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "sid")
        public int serverId;
        @MessageField(name = "k_n")
        public String kingName;
        @MessageField(name = "kdn")
        public String kingdomName;
        @MessageField(name = "fi")
        public Integer flagIcon;
        @MessageField(name = "ki")
        public Integer kingdomIcon;
        @MessageField(name = "kq")
        public Boolean kingdomQueen;
        @MessageField(name = "o_s")
        public Integer occupiedServer;
    }

    @MessageAction(action = RPCAction.ssoChangeServerKingInfo)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "server_info")
        public ViewServerInfo serverInfo;
    }
}
