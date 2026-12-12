package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCTakeAllianceTreasureReward {
    @MessageAction(action=RPCAction.allianceTreasureTakeReward)
    public static class Request extends RequestMessage {
        @MessageField(name="d", comments="活动所进行到的天数, 第一天:1, 第二天：2") // 先前由服务器的每日任务接口传给客户端，这里领奖时再传回服务器用作比较，防止天数对不上
        public Integer day;
        
        @MessageField(name="ty", comments="奖励类型，1：个人奖励 2：联盟奖励 3:任务奖励")
        public Integer type;
        
        @MessageField(name="lv", comments="奖励的等级")
        public Integer level;
    }
    
    @MessageAction(action=RPCAction.allianceTreasureTakeReward)
    public static class Response extends ResponseMessage {
        @MessageField(name="st", comments="是否领取成功, 0:未付费，不能领付费档联盟奖励  1:可以领，领取成功  2：没有贡献积分，不能领取免费档")
        public Integer status;
        
        @MessageField(name="re", comments="奖励内容")
        public List<Reward> rewards = Lists.newArrayList();
    }
}
