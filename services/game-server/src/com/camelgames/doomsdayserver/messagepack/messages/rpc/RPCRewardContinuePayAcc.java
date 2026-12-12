package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCRewardContinuePayAcc {

    @MessageAction(action = RPCAction.rewardContinuePayAcc)
    public static class Request extends RequestMessage {

        @MessageField(name = "id")
        public Integer activityId;
        
        @MessageField(name = "mojo")
        public Integer mojo;

    }
    
    @MessageAction(action = RPCAction.rewardContinuePayAcc)
    public static class Response extends ResponseMessage {
    	@MessageField(name = "r")
        public List<Reward> rewards = Lists.newArrayList();
    }

}
