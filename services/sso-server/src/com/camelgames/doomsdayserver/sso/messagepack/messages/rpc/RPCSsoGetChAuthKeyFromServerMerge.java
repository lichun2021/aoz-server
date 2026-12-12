package com.camelgames.doomsdayserver.sso.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.internalrpc.BaseRequestMessage;
import com.camelgames.messages.internalrpc.BaseResponseMessage;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

@MessageAction
public class RPCSsoGetChAuthKeyFromServerMerge {

    @MessageAction(action = RPCAction.ssoGetChAuthKeyFromServerMerge, comments = "合服时用户获取绑定账号的所有数据")
    public static class Request extends BaseRequestMessage {

        @MessageField(name = "user_id", comments = "发起请求的用户ID")
        public Long userId;

        @MessageField(name = "ch", comments = "绑定渠道")
        public String channel;

        @MessageField(name = "ch_uid", comments = "绑定ID")
        public String channelUId;

        @MessageField(name = "v_code")
        public String verificationCode;

    }

    @MessageAction(action = RPCAction.ssoGetChAuthKeyFromServerMerge)
    public static class Response extends BaseResponseMessage {

        @MessageField(name = "users")
        public List<ViewUserSimple> users;

    }

}
