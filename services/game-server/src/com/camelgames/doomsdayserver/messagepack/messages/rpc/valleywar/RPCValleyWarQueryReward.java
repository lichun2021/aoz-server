package com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityRankReward;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;
public class RPCValleyWarQueryReward {
    @MessageAction(action = RPCAction.valleyWarQueryReward, comments = "查询排名奖励")
    public static class Request extends RequestMessage {

    }
    
    @MessageAction(action = RPCAction.valleyWarQueryReward, comments = "查询排名奖励")
    public static class Response extends ResponseMessage {
        @MessageField(name = "a_r_rwd", comments = "联盟奖励 ")
        public List<ActivityRankReward> alliRankRewarList = Lists.newArrayList(); // 
        
        @MessageField(name = "p_r_rwd", comments = "查询排名奖励 个人排名")
        public List<ActivityRankReward> perRankRewarList = Lists.newArrayList(); // 排名奖励
        
        @MessageField(name = "f_r_rwd", comments = "查询排名奖励 决赛")
        public List<ActivityRankReward> finalsRankRewarList = Lists.newArrayList(); // 决赛排名奖励
        
    }
   
}
