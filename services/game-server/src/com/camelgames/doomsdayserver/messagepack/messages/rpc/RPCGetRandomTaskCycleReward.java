package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGetRandomTaskCycleReward {
    @MessageAction(action = RPCAction.getRandomTaskCycleReward)
    public static class Request extends RequestMessage {
        @Override
        public boolean isLog() {
            return true;
        }
    }

    @MessageAction(action = RPCAction.getRandomTaskCycleReward)
    public static class Response extends ResponseMessage {
        @MessageField(name = "rw")
        public List<Reward> rewards;
    }

}
