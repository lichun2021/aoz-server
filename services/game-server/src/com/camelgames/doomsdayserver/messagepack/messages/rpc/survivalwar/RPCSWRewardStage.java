package com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.survivalwar.ViewSurvivalWarGoal;
import com.camelgames.doomsdayserver.survivalwar.view.ViewSWUpdateUserData;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCSWRewardStage {

    @MessageAction(action = RPCAction.swRewardStage, comments = "地格领取阶段奖励")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "g", comments = "目标档位")
        public Long goal;
        @MessageField(name = "swid", client = false, comments = "地格warId")
        public Long warId;
    }

    @MessageAction(action = RPCAction.swRewardStage)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "user_data", client = false)
        public ViewSWUpdateUserData userData;
        @MessageField(name = "r")
        public List<Reward> rewards = Lists.newArrayList();
        @MessageField(name = "sc")
        public Long survivalCoupons;
        @MessageField(name = "g")
        public List<ViewSurvivalWarGoal> goals;
        @MessageField(name = "inn_req", client = false)
        public RPCSWRewardStage.Request innerReq;
        @MessageField(name = "tn", client = false)
        public Integer taskNum;
        @MessageField(name = "ladderRank", client = false)
        public Integer ladderRank;
        @MessageField(name = "ladderStar", client = false)
        public Integer ladderStar;
        @MessageField(name = "goal", client = false)
        public Long goal;
        @MessageField(name = "city_lvl", client = false)
        public Integer cityLvl;
    }
}
