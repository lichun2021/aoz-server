package com.camelgames.doomsdayserver.sso.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.sso.messagepack.view.ViewTaiqiServerInfo;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.internalrpc.BaseRequestMessage;
import com.camelgames.messages.internalrpc.BaseResponseMessage;
import com.camelgames.rpc.RPCAction;

@MessageAction
public class RPCTaiqiListServers {
    @MessageAction(action = RPCAction.ssoTaiqiListServers)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "v")
        public String clientVersion;
        @MessageField(name = "tq_token")
        public String taiqiToken;
        
        @MessageField(name = "ch")
        public String channel;
        
        @MessageField(name = "l")
        public Integer language;
    }

    @MessageAction(action = RPCAction.ssoTaiqiListServers)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "c_d_url")
        public String clientDownloadUrl;
        
        @MessageField(name = "zizhi") //不同渠道资质的说明
        public List<String> zizhi;

        @MessageField(name = "servers")
        public List<ViewTaiqiServerInfo> servers;
    }
}
