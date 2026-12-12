package com.camelgames.messages.internalrpc;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

public class RPCSSOGetAuthKey {
    @MessageAction(action = RPCAction.ssoGetAuthKey)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "channel")
        public String channel;
        @MessageField(name = "ch_uid")
        public String channelUId;
        @MessageField(name = "server_id")
        public Integer serverId;
        @MessageField(name = "user_id")
        public Long userId;
        @MessageField(name = "ch_app_id")
        public String channelAppId;
        @MessageField(name = "o_ch_app_id")
        public List<String> oldChannelAppIds;
    }

    @MessageAction(action = RPCAction.ssoGetAuthKey)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "users")
        public List<ViewUserSimple> users;
    }
}
