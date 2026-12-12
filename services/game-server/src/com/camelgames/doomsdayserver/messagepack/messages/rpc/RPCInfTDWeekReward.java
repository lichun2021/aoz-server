package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCInfTDWeekReward {

    @MessageAction(action = RPCAction.infTDWeekReward)
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.infTDWeekReward)
    public static class Response extends ResponseMessage {
        @MessageField(name = "h_r") //是否有塔防的奖励，这个主要是处理数据不一致的返回，会刷新提醒状态        
        public Boolean hasReward;

        @MessageField(name = "rank") //排名，第一名就是1，只有在h_r=true的时候才有意义
        public Integer rank;

        @MessageField(name = "s") //最高积分
        public Integer score;

        @MessageField(name = "r") //获得的积分
        public List<Reward> rewards;

    }

}
