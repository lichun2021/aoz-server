package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewInCitywarActivityRank;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGetInCityWarActivityRank {
    @MessageAction(action = RPCAction.getInCityWarActivityRank)
    public static class Request extends RequestMessage {
        @MessageField(name = "act_id", comments = "当前活动的id")
        public int activityId;
    }

    @MessageAction(action = RPCAction.getInCityWarActivityRank)
    public static class Response extends ResponseMessage {
        @MessageField(name = "c_r", comments = "当前活跃活动的排名")
        public ViewInCitywarActivityRank currentRank;

        @MessageField(name = "h_r", comments = "历史活动排名")
        public List<ViewInCitywarActivityRank> historyRanks = Lists.newArrayList();
        @MessageField(name = "r_s_limit", comments = "上榜最低积分")
        public Integer rankScoreLimit;
    }

}
