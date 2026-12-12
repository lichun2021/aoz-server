package com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCShareUnrivaledMonthlyActivity {

    @MessageAction(action = RPCAction.shareUnrivaledMonthlyActivity)
    public static class Request extends RequestMessage {

        @MessageField(name = "s_t")
        public Boolean shareToWorld;

        @MessageField(name = "s")
        public Integer score;
    }
}
