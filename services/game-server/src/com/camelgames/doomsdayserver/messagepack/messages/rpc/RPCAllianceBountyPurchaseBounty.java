package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBountyPersonalMilestone;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAllianceBountyPurchaseBounty {
    @MessageAction(action=RPCAction.allianceBountyPurchaseBounty)
    public static class Request extends RequestMessage {
        
        @MessageField(name = "aid", comments = "活动id")
        public long activityId;
        
        @MessageField(name = "b", comments = "购买的赏金数")
        public int purchaseBounty;
        
        @MessageField(name = "mojo", comments = "花费的黄金数")
        public int mojoCost;
    }
    
    @MessageAction(action=RPCAction.allianceBountyPurchaseBounty)
    public static class Response extends ResponseMessage {
        
        @MessageField(name = "st", comments = "返回的状态，0=成功  1=黄金不足")
        public int status;
        
        @MessageField(name = "b", comments = "购买后的赏金")
        public int bounty;
        
        @MessageField(name = "lv", comments = "购买后所处的免费奖励（解锁进阶奖励的话包括进阶奖励）的等级")
        public int level;
        
        @MessageField(name = "r", comments = "购买后的奖励解锁情况")
        public List<ViewAllianceBountyPersonalMilestone> rewards;
    }
}
