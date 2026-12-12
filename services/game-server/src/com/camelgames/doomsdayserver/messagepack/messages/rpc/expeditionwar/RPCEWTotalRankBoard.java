package com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWHistory;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWServerSimple;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWUserHistory;
import com.google.common.collect.Lists;

public class RPCEWTotalRankBoard {

    @MessageAction(action = RPCAction.ewTotalRankBoard, comments = "新远征-排行榜")
    public static class Request extends RequestMessage {
        @MessageField(name = "rt", comments = "1:初赛, 2:半决赛, 3:决赛  4.个人 5.历史-王国 6.历史-个人 7.本轮战斗-王国 8.本轮战斗-联盟 9.本轮战斗-个人")
        public Integer rankType; // 1:初赛, 2:半决赛, 3:决赛 4.个人 5.历史-王国 6.历史-个人
                                 // 7.本轮战斗-王国 8.本轮战斗-联盟 9.本轮战斗-个人
    }

    @MessageAction(action = RPCAction.ewTotalRankBoard)
    public static class Response extends ResponseMessage {
        @MessageField(name = "lb")
        public ViewEWServerSimple lastWinner;
        @MessageField(name = "cr")
        public Integer currentRank = -1;
        @MessageField(name = "cs")
        public Long currentScore;

        @MessageField(name = "l012")
        public List<ViewEWServerSimple> list012 = Lists.newArrayList();
        @MessageField(name = "l3")
        public List<ViewUserSimple> list3 = Lists.newArrayList();
        @MessageField(name = "l4")
        public List<ViewEWHistory> list4 = Lists.newArrayList();
        @MessageField(name = "l5")
        public List<ViewEWUserHistory> list5 = Lists.newArrayList();
        @MessageField(name = "l6")
        public List<ViewEWServerSimple> list6 = Lists.newArrayList();
        @MessageField(name = "l7")
        public List<ViewAlliance> list7 = Lists.newArrayList();
        @MessageField(name = "l8")
        public List<ViewUserSimple> list8 = Lists.newArrayList();
    }

}
