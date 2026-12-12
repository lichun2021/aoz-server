package com.camelgames.doomsdayserver.messagepack.messages.rpc.newPortfolioActivities;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCDecorateChrisTreeUseItem {

    @MessageAction(action = RPCAction.decorateChrisTreeUseItem, comments = "使用道具")
    public static class Request extends RequestMessage {

        @MessageField(name = "act_id", comments = "活动id")
        public Long activityId;
        
        @MessageField(name = "gid", comments = "道具id")
        public int gid;
        
        @MessageField(name = "c", comments = "道具数量")
        public int count;
    }
    
    @MessageAction(action = RPCAction.decorateChrisTreeUseItem)
    public static class Response extends ResponseMessage {
        
        @MessageField(name = "reward")
        public List<Reward> reward =Lists.newArrayList();
        
        @MessageField(name = "score", comments = "积分")
        public int score;

        @MessageField(name = "alli_score", comments = "联盟积分")
        public int alliScore;
    }

}
