package com.camelgames.doomsdayserver.messagepack.messages.rpc.newPortfolioActivities;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCDecorateChrisTreeShop {
    
    @MessageAction(action = RPCAction.decorateChrisTreeShop, comments = "购买道具")
    public static class Request extends RequestMessage{
        
        @MessageField(name = "act_id", comments = "活动id")
        public Long activityId;
        
        @MessageField(name = "gid", comments = "道具id")
        public int gid;
        
        @MessageField(name = "c", comments = "道具数量")
        public int count;
    
    }
    
    @MessageAction(action = RPCAction.decorateChrisTreeShop)
    public static class Response extends ResponseMessage {
        
        @MessageField(name = "h_b")
        public List<Reward> haveBuy;
    }

}
