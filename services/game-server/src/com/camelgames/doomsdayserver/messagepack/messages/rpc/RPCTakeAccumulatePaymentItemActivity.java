package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTakeAccumulatePaymentItemActivity {

    @MessageAction(action = RPCAction.takeAccumulatePaymentItemActivity)
    public static class Request extends RequestMessage {
        @MessageField(name = "id")
        public long id;

        @MessageField(name = "index")
        public int index; //相关奖励的编号

    }

    @MessageAction(action = RPCAction.takeAccumulatePaymentItemActivity)
    public static class Response extends ResponseMessage {
        @MessageField(name = "r")
        public Reward reward;
    }

}
