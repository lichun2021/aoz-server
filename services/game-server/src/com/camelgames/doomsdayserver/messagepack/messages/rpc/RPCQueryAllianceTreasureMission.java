package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCQueryAllianceTreasureMission {
    @MessageAction(action=RPCAction.allianceTreasureMission)
    public static class Request extends RequestMessage {
    }
    
    @MessageAction(action=RPCAction.allianceTreasureMission)
    public static class Response extends ResponseMessage {
        @MessageField(name="l_t", comments="今日任务还有多久结束，单位秒")
        public Integer leftTime;

        @MessageField(name="d", comments="活动所进行到的天数, 第一天:1, 第二天：2")
        public Integer day;
        
        @MessageField(name="q_t", comments="任务类型，1：攻击n次怪物 2：完成n次联盟捐献")
        public Integer questType;
        
        @MessageField(name="n", comments="任务完成所需次数")
        public Integer total;
        
        @MessageField(name="c", comments="目前已完成的次数")
        public Integer cur;
        
        @MessageField(name="st", comments="领取奖励的状态, 0：未完成不可领 1:可以领取 2：已领取")
        public Integer status;
        
        @MessageField(name="des", comments="今日任务的任务描述")
        public String description;
        
        @MessageField(name="sc", comments="完成任务给联盟贡献的积分")
        public Integer score;
        
        @MessageField(name= "re", comments="任务奖励")
        public List<Reward> rewards = Lists.newArrayList();
    }
}
