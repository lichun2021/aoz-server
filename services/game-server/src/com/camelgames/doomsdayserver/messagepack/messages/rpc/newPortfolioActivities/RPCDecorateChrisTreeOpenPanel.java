package com.camelgames.doomsdayserver.messagepack.messages.rpc.newPortfolioActivities;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.PageShowShopExMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRankInfo;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCDecorateChrisTreeOpenPanel {

    @MessageAction(action = RPCAction.decorateChrisTreeOpenPanel, comments = "打开面板")
    public static class Request extends RequestMessage {

        @MessageField(name = "act_id", comments = "活动id")
        public Long activityId;
    }

    @MessageAction(action = RPCAction.decorateChrisTreeOpenPanel)
    public static class Response extends ResponseMessage {

        @MessageField(name = "a_i")
        public ViewRankInfo alliInfo = new ViewRankInfo();

        @MessageField(name = "u_i")
        public ViewRankInfo userInfo = new ViewRankInfo();

        @MessageField(name = "h_b")
        public List<Reward> haveBuy;

        @MessageField(name = "s_r_t")
        public int shopRefTime;
        
        @MessageField(name = "h_b_e")
        public List<Reward> haveBuyEx;

        @MessageField(name = "h_b_e_s")
        public List<PageShowShopExMessage> pageShowShopExMessages = Lists.newArrayList();

    }

}
