package com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityRankReward;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCTkQueryReward {
    @MessageAction(action = RPCAction.tkQueryReward, comments = "查询排名奖励")
    public static class Request extends RequestMessage {

        @MessageField(name = "i", comments = "查询标志: index为1 的时候返回个人的， index为2 返回另外两个")
        public Integer index;

    }
    
    @MessageAction(action = RPCAction.tkQueryReward, comments = "查询排名奖励")
    public static class Response extends ResponseMessage {
        @MessageField(name = "a_r_rwd", comments = "联盟奖励 ")
        public List<ActivityRankReward> alliRankRewarList = Lists.newArrayList();
        
        @MessageField(name = "p_r_rwd", comments = "查询排名奖励 个人排名")
        public List<ActivityRankReward> perRankRewarList = Lists.newArrayList();
        
        @MessageField(name = "f_r_rwd", comments = "查询排名奖励 决赛")
        public List<ActivityRankReward> finalsRankRewarList = Lists.newArrayList();
        
    }
   
}
