package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGetComebackReward {

    @MessageAction(action = RPCAction.getComebackReward)
    public static class Request extends RequestMessage {
        
    }

    @MessageAction(action = RPCAction.getComebackReward)
    public static class Response extends ResponseMessage {

        @MessageField(name = "s")
        public Integer comebackState;
        
        @MessageField(name = "r")
        public List<Reward> rewards = Lists.newArrayList();

    }

}
