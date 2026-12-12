package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBountyMission;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAllianceBountyMissionBoard {
    @MessageAction(action = RPCAction.allianceBountyShowMission)
    public static class Request extends CrossRequestMessage {
        
        @MessageField(name = "aid", comments = "活动的id")
        public long activityId;
    }
    
    @MessageAction(action = RPCAction.allianceBountyShowMission)
    public static class Response extends CrossResponseMessage {
        
        @MessageField(name = "b", comments = "赏金")
        public int bounty;
        
        @MessageField(name="cnt", comments = "今天可接任务的次数")
        public int count;
        
        @MessageField(name="by_m", comments = "今日已购买任务次数")
        public int buyMissionCount;
        
        @MessageField(name = "by_up", comments = "每日购买任务次数的上限")
        public int BuyMissionUpperBound;
        
        @MessageField(name = "by_c", comments = "购买任务次数所需黄金")
        public int buyMissionCostMojo;
        
        @MessageField(name = "ref", comments = "配置的自动刷新的间隔，单位秒")
        public int autoRefresh;
        
        @MessageField(name="inter", comments = "距离下一次自动刷新赏金榜的倒计时，单位秒")
        public int nextRefreshInterval;

        @MessageField(name = "re_b", comments = "已手动刷新赏金榜次数")
        public int refreshBoardCount;

        @MessageField(name = "re_c", comments = "手动刷新所需黄金")
        public int refreshBoardCostMojo;
        
        @MessageField(name = "board", comments = "赏金榜")
        public List<ViewAllianceBountyMission> missions;
    }
}
