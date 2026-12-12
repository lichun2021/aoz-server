package com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTkFinalRank;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCTKQueryAlliRank {

    @MessageAction(action = RPCAction.tkQueryAlliRank, comments = "查询联盟排行榜 ")
    public static class Request extends RequestMessage {
        
        @MessageField(name = "i", comments = "查询联盟排行榜 ")
        public int index ;
 
    }

    @MessageAction(action = RPCAction.tkQueryAlliRank)
    public static class Response extends ResponseMessage {
         @MessageField(name = "r", comments = "查询小组赛排行榜 ")
         public List<ViewAlliance> ranks = Lists.newArrayList();

        @MessageField(name = "f_r", comments = "查询进行中积分赛排行榜 ")
        public List<ViewAlliance> finalRanks = Lists.newArrayList();

        @MessageField(name = "f_f_r", comments = "第一轮积分赛排行榜 ")
        public List<ViewTkFinalRank> firstPeriodRanks = Lists.newArrayList();

        @MessageField(name = "s_f_r", comments = "第二轮积分赛排行榜 ")
        public List<ViewTkFinalRank> secondPeriodRanks = Lists.newArrayList();

        @MessageField(name = "t_f_r", comments = "第三轮积分赛排行榜 ")
        public List<ViewTkFinalRank> thirdPeriodRanks  = Lists.newArrayList();

    }
}
