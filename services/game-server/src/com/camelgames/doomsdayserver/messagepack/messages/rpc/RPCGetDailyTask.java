package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGetDailyTask {

    @MessageAction(action = RPCAction.getDailyTask)
    public static class Request extends RequestMessage {
        @Override
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.getDailyTask)
    public static class Response extends ResponseMessage {
        @MessageField(name = "s")
        public Integer currentScore;

        @MessageField(name = "r")
        public List<Integer> rewardIndex = Lists.newArrayList();

        @MessageField(name = "t")
        public Integer timeLeft;

        @MessageField(name = "p")
        public List<Integer> process = Lists.newArrayList();

    }

}
