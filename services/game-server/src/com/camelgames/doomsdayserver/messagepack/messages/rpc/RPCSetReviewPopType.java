package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSetReviewPopType {

    @MessageAction(action = RPCAction.setReviewPopType)
    public static class Request extends RequestMessage {
        @MessageField(name = "gid")
        public Integer gid;
        @MessageField(name = "t")
        public Integer reviewPopType;
    }

}
