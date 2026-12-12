package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCConsumeActivityBuy {
    @MessageAction(action = RPCAction.consumeActivityBuy)
    public static class Request extends RequestMessage {
        @MessageField(name = "aid")
        public int activityId;
        @MessageField(name = "count")
        public int count;
        @MessageField(name = "useMojo")
        public boolean useMojo = false;
    }

    @MessageAction(action = RPCAction.consumeActivityBuy)
    public static class Response extends ResponseMessage {
        @MessageField(name = "count")
        public int count;
        @MessageField(name = "rew")
        public List<Reward> rewards;
    }
}
