package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAllianceBountyTakeReward {
    @MessageAction(action=RPCAction.allianceBountyTakeReward)
    public static class Request extends RequestMessage {     
        
        @MessageField(name="paid", comments="是否领取付费奖励，true=付费奖励  false=免费奖励")
        public boolean isPaidReward;
        
        @MessageField(name="lv", comments="奖励的等级")
        public int level;
    }
    
    @MessageAction(action=RPCAction.allianceBountyTakeReward)
    public static class Response extends ResponseMessage {
        
        @MessageField(name="st", comments="领取奖励的返回状态， 0=成功  1=未达到所需赏金  2=免费玩家不能领付费奖励  3=已领取过")
        public int status;
        
        @MessageField(name="re", comments="奖励内容")
        public List<Reward> rewards;
    }
}
