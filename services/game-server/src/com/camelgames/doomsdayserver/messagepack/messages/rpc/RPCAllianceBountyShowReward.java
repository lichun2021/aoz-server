package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBountyPersonalMilestone;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAllianceBountyShowReward {
    @MessageAction(action = RPCAction.allianceBountyShowReward)
    public static class Request extends CrossRequestMessage {
        
        @MessageField(name = "aid", comments = "活动的id")
        public long activityId;
    }
    
    @MessageAction(action = RPCAction.allianceBountyShowReward)
    public static class Response extends CrossResponseMessage {
        
        @MessageField(name = "r", comments = "奖励")
        public List<ViewAllianceBountyPersonalMilestone> rewards;
        
        @MessageField(name = "b", comments = "赏金")
        public int bounty;
        
        @MessageField(name = "lv", comments = "玩家所处的奖励等级")
        public int level;
        
        @MessageField(name = "paid", comments = "是否可领付费奖励")
        public boolean isPaid;
        
        @MessageField(name = "exch", comments = "直接用黄金购买1赏金，需要花费的黄金")
        public int goldRation;
        
        @MessageField(name = "show", comments = "进阶奖励 的展示")
        public List<Reward> rewardShow;
    }
}
