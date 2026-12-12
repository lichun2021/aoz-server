package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewOpenPowerImproveRank;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewOpenPowerImproveTask;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class RPCOpenPowerImproveQuery {
    @MessageAction(action = RPCAction.openPowerImproveQuery)
    public static class Request extends RequestMessage {
        @MessageField(name = "aid", comments = "活动的id")
        public long activityId;
    }
    
    @MessageAction(action = RPCAction.openPowerImproveQuery)
    public static class Response extends ResponseMessage {
        @MessageField(name = "s", comments = "当前阶段:1.冲榜；2.展示")
        public int state;
        
        @MessageField(name = "r", comments = "排行榜")
        public List<ViewOpenPowerImproveRank> ranks = Lists.newArrayList();
        
        @MessageField(name = "sr", comments = "自己的排行")
        public ViewOpenPowerImproveRank selfRank;
        
        @MessageField(name = "t")
        public int type;
        
        @MessageField(name = "task")
        public List<ViewOpenPowerImproveTask> tasks = Lists.newArrayList();
        
        @MessageField(name = "scr")
        public Long score;
        
        @MessageField(name = "pw")
        public Long power;
        
        @MessageField(name = "pts")
        public Map<Integer, Integer> powerToScore;
        
        @MessageField(name = "mr")
        public int maxRank;
    }
}
