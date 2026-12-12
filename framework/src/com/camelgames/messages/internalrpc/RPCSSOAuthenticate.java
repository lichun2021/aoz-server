package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

public class RPCSSOAuthenticate {
    @MessageAction(action = RPCAction.ssoAuth)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "au_k")
        public String authKey;
        @MessageField(name = "server_id")
        public int serverId;
        @MessageField(name = "lan")
        public int language;

        @MessageField(name = "l_c")
        public String loginChannel;
    }

    @MessageAction(action = RPCAction.ssoAuth)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "user")
        public ViewUserSimple user;

        @MessageField(name = "r_d")
        public String registerDeviceId;
        
        @MessageField(name = "sso_server_id")
        public Integer ssoServerId;

        @MessageField(name = "sso_user_id")
        public Long ssoUserId;

        @MessageField(name = "taiqi_channel")
        public String channelTaiqi;
        
        @MessageField(name = "inh_s", comments = "继承实名认证状态")
        public Integer inheritStatus;

        @MessageField(name = "inh_p", comments = "继承实名认证状态pi值")
        public String inheritPi;

        @MessageField(name = "i_dma_a")
        public Integer isDMAAgree;

    }
}
