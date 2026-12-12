package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGetRandomTaskReward {

    @MessageAction(action = RPCAction.getRandomTaskReward)
    public static class Request extends RequestMessage {
        @MessageField(name = "tid")
        public int taskId;

        @Override
        public boolean isLog() {
            return true;
        }
    }

    @MessageAction(action = RPCAction.getRandomTaskReward)
    public static class Response extends ResponseMessage {
        @MessageField(name = "rw")
        public List<Reward> rewards;
    }
}
