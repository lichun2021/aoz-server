package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCReport {

    @MessageAction(action = RPCAction.report)
    public static class Request extends RequestMessage {

        @MessageField(name = "id")
        public Long id;

        @MessageField(name = "uid")
        public Long userId;

        @MessageField(name = "t")
        public Integer type; // 0:bbs帖子 1:评论

    }

    @MessageAction(action = RPCAction.report)
    public static class Response extends ResponseMessage {

        @MessageField(name = "ok")
        public Integer ok;

    }

}
