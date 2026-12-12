package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWHornor;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRankInfo;
import com.google.common.collect.Lists;

public class RPCAllCommonRankInfoForFirstOne {

    @MessageAction(action = RPCAction.getAllCommonRankInfoForFirstOne, comments = "获取所有通用排行榜数据第一名")
    public static class Request extends RequestMessage {

        @MessageField(name = "s_i")
        public int serverId;

    }

    @MessageAction(action = RPCAction.getAllCommonRankInfoForFirstOne)
    public static class Response extends ResponseMessage {

        @MessageField(name = "r")
        public List<ViewRankInfo> ranks = Lists.newArrayList();

        @MessageField(name = "h")
        public ViewEWHornor hornor = new ViewEWHornor();
        
        @MessageField(name = "s_st")
        public Boolean starRewardStatus; // 是否能领取星球榜今日奖励 true：可以 false：不可以
        
        @MessageField(name = "w_st")
        public Boolean worldRewardStatus; // 是否能领取本服榜今日奖励 true：可以 false：不可以
        
        @MessageField(name = "re")
        public List<Reward> rewards = Lists.newArrayList(); // 排行榜奖励内容
    }

}
