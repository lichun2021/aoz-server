package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCETCureSoldier {
    @MessageAction(action = RPCAction.etCureSoldier)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.etCureSoldier)
    public static class Response extends ResponseMessage {
        @MessageField(name = "cs")
        public List<Integer> cureSoldiers;
        @MessageField(name = "soldiers")
        public List<Integer> soldiers;
        @MessageField(name = "wounded")
        public List<Integer> wounded;
        @MessageField(name = "fct")
        public Integer finishCureTime;
        @MessageField(name = "mct")
        public Integer minCureTime;
        @MessageField(name = "sct")
        public Integer startCureTime;
    }
}
