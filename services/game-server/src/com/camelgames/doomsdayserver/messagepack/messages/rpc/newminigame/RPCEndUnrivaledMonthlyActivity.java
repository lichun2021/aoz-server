package com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCEndUnrivaledMonthlyActivity {

    @MessageAction(action = RPCAction.endUnrivaledMonthlyActivity)
    public static class Request extends RequestMessage {

        @MessageField(name = "k")
        public String key; // 随机生成key

        @MessageField(name = "da")
        public String data;

        @MessageField(name = "si")
        public String signature;
    }

    @MessageAction(action = RPCAction.endUnrivaledMonthlyActivity)
    public static class Response extends ResponseMessage {

    }
}
