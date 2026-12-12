package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBountyMission;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAllianceBountyRefreshBountyBoard {
    @MessageAction(action = RPCAction.allainceBountyRefreshBoard)
    public static class Request extends CrossRequestMessage {
        
        @MessageField(name = "aid", comments = "活动的id")
        public long activityId;
        
        @MessageField(name = "paid", comments = "是否花费黄金更新， 手动花费=true，自动刷新=false")
        public boolean paidMojo;
    }
    
    @MessageAction(action = RPCAction.allainceBountyRefreshBoard)
    public static class Response extends CrossResponseMessage {
        
        @MessageField(name = "board", comments = "刷新后的赏金任务榜")
        public List<ViewAllianceBountyMission> missions;
        
        @MessageField(name="inter", comments = "距离下一次自动刷新赏金榜的倒计时，单位秒")
        public int nextRefreshInterval;

        @MessageField(name = "re_b", comments = "已手动刷新赏金榜次数")
        public int refreshBoardCount;

        @MessageField(name = "re_c", comments = "手动刷新所需黄金")
        public int refreshBoardCostMojo;
    }
}
