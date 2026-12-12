package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewReviewPop;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGetReviewPopType {

    @MessageAction(action = RPCAction.getReviewPopType)
    public static class Response extends ResponseMessage {
        @MessageField(name = "pop")
        public ViewReviewPop reviewPop;
    }

}
