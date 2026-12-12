package com.camelgames.doomsdayserver.messagepack.messages.rpc.buildActivity;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityRankReward;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCBuildActivityQueryRank {
    @MessageAction(action = RPCAction.buildActivityQueryRank)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.buildActivityQueryRank)
    public static class Response extends ResponseMessage {
        @MessageField(name = "r")
        public List<ViewUserSimple> ranks = Lists.newArrayList();

        @MessageField(name = "s_r")
        public ViewUserSimple selfRank;

        @MessageField(name = "m_r" ,comments = "自己的排行 如果为空则是没有进入排行" )
        public Integer myRank;

        @MessageField(name = "rwd", comments = "")
        public List<ActivityRankReward> rewards = Lists.newArrayList(); // 排名奖励
    }
}
