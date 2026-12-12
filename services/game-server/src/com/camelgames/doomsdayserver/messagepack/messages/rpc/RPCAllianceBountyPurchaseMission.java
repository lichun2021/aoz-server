package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBountyMission;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAllianceBountyPurchaseMission {
    @MessageAction(action=RPCAction.allianceBountyPurchaseMission)
    public static class Request extends RequestMessage {     
        
        @MessageField(name="aid", comments="活动id")
        public long activityId;
    }
    
    @MessageAction(action=RPCAction.allianceBountyPurchaseMission)
    public static class Response extends ResponseMessage {
        
        @MessageField(name="st", comments = "返回的状态，0=成功  1=黄金不足  2=已达购买次数上限")
        public int status;
        
        @MessageField(name = "cnt", comments = "今日可接任务的次数")
        public int missionRemainCount;
        
        @MessageField(name = "by_m", comments = "已购买任务的次数")
        public int buyMissionCount;
        
        @MessageField(name = "next", comments = "下次购买任务次数所需黄金")
        public int nextMojoCost;
        
        @MessageField(name = "cur", comments = "当前的任务状态，消耗黄金可能影响消耗黄金任务的状态")
        public ViewAllianceBountyMission currentMission;
    }
}