package com.camelgames.doomsdayserver.messagepack.messages.rpc.fifthAnniversary;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.fifthAnniversary.ViewGiveFlowerItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.fifthAnniversary.ViewGiveFlowerRankReward;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCFifthAnniversaryGiveFlowerQuery {

    @MessageAction(action = RPCAction.fifthAnniversaryGiveFlowerQuery)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.fifthAnniversaryGiveFlowerQuery)
    public static class Response extends ResponseMessage {

        @MessageField(name = "f_r")
        public List<ViewUserSimple> flowerRank = Lists.newArrayList();

        @MessageField(name = "f_u_r")
        public ViewUserSimple flowerUserRank;

        @MessageField(name = "g_f_r")
        public List<ViewUserSimple> giveFlowerRank = Lists.newArrayList();

        @MessageField(name = "g_f_u_r")
        public ViewUserSimple giveFlowerUserRank;

        @MessageField(name = "g_f_i")
        public List<ViewGiveFlowerItem> giveFlowerItems;

        @MessageField(name = "s_r_r")
        public List<ViewGiveFlowerRankReward> showRankRewards;

        @MessageField(name = "s_g_r_r")
        public List<ViewGiveFlowerRankReward> showGiveRankRewards;

        @MessageField(name = "t_s")
        public List<Integer> tips;

        @MessageField(name = "s_p")
        public Integer sendPoint;

        @MessageField(name = "r_p")
        public Integer receivePoint;

        @MessageField(name = "c_m_s_l")
        public Integer currentMileStoneLevel;

        @MessageField(name = "t_m_s_l")
        public Integer totalMileStoneLevel;

        @MessageField(name = "n_g")
        public Boolean needGuide;

    }
}
