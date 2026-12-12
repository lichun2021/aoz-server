package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCActivityLottery {
    @MessageAction(action = RPCAction.activityLottery)
    public static class Request extends RequestMessage {
        @MessageField(name = "aid")
        public int activityId;
        @MessageField(name = "id")
        public int id; //抽奖id
        @MessageField(name = "count")
        public int count;
    }
    
    @MessageAction(action = RPCAction.activityLottery)
    public static class Response extends ResponseMessage {
        @MessageField(name = "rewards")
        public List<Reward> rewards = Lists.newArrayList();
    }
}
