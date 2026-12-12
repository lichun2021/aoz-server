package com.camelgames.doomsdayserver.sso.messagepack.messages.rpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.internalrpc.BaseRequestMessage;
import com.camelgames.rpc.RPCAction;

@MessageAction
public class RPCSsoSendVertifyCodeFromServerMerge {

    @MessageAction(action = RPCAction.ssoSendVertifyCodeFromServerMerge, comments = "合服时发送验证码")
    public static class Request extends BaseRequestMessage {

        @MessageField(name = "user_id", comments = "发起请求的用户ID")
        public Long userId;

        @MessageField(name = "ph", comments = "手机号")
        public String phone;

    }

}
