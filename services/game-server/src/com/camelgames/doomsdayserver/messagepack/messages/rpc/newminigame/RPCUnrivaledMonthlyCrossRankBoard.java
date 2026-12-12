package com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.minigame.ViewUnrivaledMonthlyActivityRank;
import com.camelgames.doomsdayserver.messagepack.messages.view.minigame.ViewUnrivaledMonthlyActivityRankReward;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCUnrivaledMonthlyCrossRankBoard {

    @MessageAction(action = RPCAction.unrivaledMonthlyCrossRankBoard)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.unrivaledMonthlyCrossRankBoard)
    public static class Response extends ResponseMessage {

        @MessageField(name = "ra")
        public List<ViewUnrivaledMonthlyActivityRank> rank = Lists.newArrayList();

        @MessageField(name = "u_r")
        public ViewUserSimple userRank;

        @MessageField(name = "re")
        public List<ViewUnrivaledMonthlyActivityRankReward> reward = Lists.newArrayList();
    }
}
