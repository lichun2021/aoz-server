package com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCEnhanceUnrivaledMonthlyActivity {

    @MessageAction(action = RPCAction.enhanceUnrivaledMonthlyActivity)
    public static class Request extends RequestMessage {

        @MessageField(name = "en")
        public Boolean enhance;

        @MessageField(name = "ua")
        public Boolean useAll;
    }

    @MessageAction(action = RPCAction.enhanceUnrivaledMonthlyActivity)
    public static class Response extends ResponseMessage {
        @MessageField(name = "c_l")
        public Integer currentLevel;

        @MessageField(name = "ts")
        public List<Integer> tips;
    }
}
