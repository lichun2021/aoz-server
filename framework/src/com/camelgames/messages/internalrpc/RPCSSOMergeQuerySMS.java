package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSSOMergeQuerySMS {

    @MessageAction(action = RPCAction.ssoMergeQuerySMS, comments = "合服时发送验证码")
    public static class Request extends BaseRequestMessage {

        @MessageField(name = "uid")
        public Long userId;

        @MessageField(name = "cell_num")
        public String cellNum;

    }

    @MessageAction(action = RPCAction.ssoMergeQuerySMS)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "ch_uid")
        public String channelUserId;
    }

}
