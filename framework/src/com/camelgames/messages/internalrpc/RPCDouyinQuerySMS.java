package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCDouyinQuerySMS {
    @MessageAction(action = RPCAction.douyinQuerySMS)
    public static class Request extends BaseRequestMessage {

        @MessageField(name = "cell_num")
        public String cellNum;

    }

    @MessageAction(action = RPCAction.douyinQuerySMS)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "uid")
        public Long userId;
        @MessageField(name = "ch_uid")
        public String channelUserId;
    }
}
