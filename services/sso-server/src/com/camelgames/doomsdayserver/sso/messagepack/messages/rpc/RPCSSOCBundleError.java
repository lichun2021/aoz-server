package com.camelgames.doomsdayserver.sso.messagepack.messages.rpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.internalrpc.BaseRequestMessage;
import com.camelgames.rpc.RPCAction;

public class RPCSSOCBundleError {
    @MessageAction(action = RPCAction.ssoCBundleError)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "ch")
        public String channel;
        @MessageField(name = "d_id")
        public String deviceId;
        @MessageField(name = "d_m")
        public String deviceModel;
        @MessageField(name = "c_v")
        public String clientVersion;
        @MessageField(name = "e_t")
        public String errorText;
        /**
         * type   含义
         * 0        c#更新报错
         * 1        客户端socket抛异常
         * 2        login消息处理超时或者返回失败
         */
        @MessageField(name = "t")
        public Integer type;
        @MessageField(name = "l_u")
        public String logUserId;
    }

}
