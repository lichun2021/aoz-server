package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSSOCreateNewUser {
    @MessageAction(action = RPCAction.ssoCreateNewUser)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "uid")
        public long userId;

        @MessageField(name = "choose_svr")
        public Integer chooseServerId;
        
        @MessageField(name = "inh_s", comments = "继承实名认证状态")
        public Integer inheritStatus;

        @MessageField(name = "inh_p", comments = "继承实名认证状态pi值")
        public String inheritPi;
    }

    @MessageAction(action = RPCAction.ssoCreateNewUser)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "au_k")
        public String authKey;
        @MessageField(name = "uid")
        public long userId;
        @MessageField(name = "sid")
        public Integer serverId;
    }
}
