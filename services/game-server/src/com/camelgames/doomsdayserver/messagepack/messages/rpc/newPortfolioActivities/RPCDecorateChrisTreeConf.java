package com.camelgames.doomsdayserver.messagepack.messages.rpc.newPortfolioActivities;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityRankReward;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ItemShopMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShowRatio;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCDecorateChrisTreeConf {

    @MessageAction(action = RPCAction.decorateChrisTreeGetConf, comments = "获取conf")
    public static class Request extends RequestMessage {

        @MessageField(name = "act_id", comments = "活动id")
        public Long activityId;
    }

    @MessageAction(action = RPCAction.decorateChrisTreeGetConf)
    public static class Response extends ResponseMessage {

        @MessageField(name = "icon")
        public String icon1;

        @MessageField(name = "bg")
        public String bg1;

        @MessageField(name = "bg2")
        public String bg2;

        @MessageField(name = "bg3")
        public String bg3;

        @MessageField(name = "tm", comments = "主题内容的int值，不同类型看运营和客户端的定义后端只是读取了数字下发")
        public Integer theme;

        @MessageField(name = "m")
        public String model3D;

        @MessageField(name = "per_list")
        public List<ActivityRankReward> perRankRewarList;

        @MessageField(name = "alli_list")
        public List<ActivityRankReward> alliRankRewarList;

        @MessageField(name = "s_l", comments = "商城数据")
        public List<ItemShopMessage> shopList;
        
        @MessageField(name = "j")
        public List<String> jumpIds = Lists.newArrayList();
        
        @MessageField(name = "e_s_l", comments = "兑换商城数据")
        public List<ItemShopMessage> exShopList;
        
        @MessageField(name = "content")
        public String content;
        
        @MessageField(name = "r_s_l")
        public int rankScoreLimit;
    
        @MessageField(name = "s_ratio", comments = "奖励概率公示")
        public List<ViewShowRatio> showRatioList;
    }

}
