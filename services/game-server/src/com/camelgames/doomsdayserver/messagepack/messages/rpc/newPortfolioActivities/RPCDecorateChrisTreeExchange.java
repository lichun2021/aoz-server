package com.camelgames.doomsdayserver.messagepack.messages.rpc.newPortfolioActivities;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.PageShowShopExMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCDecorateChrisTreeExchange {
    
    @MessageAction(action = RPCAction.decorateChrisTreeExchange, comments = "兑换商店兑换道具")
    public static class Request extends RequestMessage{
        
        @MessageField(name = "act_id", comments = "活动id")
        public Long activityId;
        
        @MessageField(name = "gid", comments = "道具id")
        public int gid;
        
        @MessageField(name = "level", comments = "道具等级")
        public int level;
        
        @MessageField(name = "c", comments = "道具数量")
        public int count;

        @MessageField(name = "p_s", comments = "页签")
        public Integer pageShow;
    }

    @MessageAction(action = RPCAction.decorateChrisTreeExchange)
    public static class Response extends ResponseMessage {
        
        @MessageField(name = "h_b_e_s")
        public List<PageShowShopExMessage> pageShowShopExMessages= Lists.newArrayList();
    }
}
