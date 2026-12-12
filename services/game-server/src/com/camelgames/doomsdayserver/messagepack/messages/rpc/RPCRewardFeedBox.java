package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCRewardFeedBox {

    @MessageAction(action = RPCAction.rewardFeedBox)
    public static class Request extends RequestMessage {

        @MessageField(name = "id")
        public Integer activityId;
        
        @MessageField(name = "lv")
        public Integer level;
        
        @MessageField(name = "type")
        public Integer type;//1是普通奖励 2 解锁奖励

    }

    @MessageAction(action = RPCAction.rewardFeedBox)
    public static class Response extends ResponseMessage {
    	@MessageField(name = "r")
        public List<Reward> rewards = Lists.newArrayList();

        @MessageField(name = "a")
        public Boolean all = false;
    }
}
