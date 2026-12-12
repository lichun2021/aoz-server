package com.camelgames.messages.internalrpc;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

public class RPCSSOMergeQueryUser {

    @MessageAction(action = RPCAction.ssoMergeQueryUser, comments = "合服时查询绑定用户 ")
    public static class Request extends BaseRequestMessage {

        @MessageField(name = "channel")
        public String channel;

        @MessageField(name = "ch_uid")
        public String channelUId;

        @MessageField(name = "uid")
        public Long userId;

        @MessageField(name = "v_code")
        public String verificationCode;

    }

    @MessageAction(action = RPCAction.ssoMergeQueryUser)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "users")
        public List<ViewUserSimple> users;
    }

}
