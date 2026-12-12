package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCRewardDiligence {

    @MessageAction(action = RPCAction.rewardDiligence)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.rewardDiligence)
    public static class Response extends ResponseMessage {
        @MessageField(name = "cu_val")
        public int currentDiligence;
        
        @MessageField(name = "s_s")
        public List<Integer> stepStatus = Lists.newArrayList();
    }

}
