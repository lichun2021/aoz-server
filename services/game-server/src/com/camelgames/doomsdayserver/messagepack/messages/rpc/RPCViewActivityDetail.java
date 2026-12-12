package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewActivityRankRewards;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCViewActivityDetail {
    @MessageAction(action = RPCAction.viewActivityDetail)
    public static class Request extends RequestMessage {
        @MessageField(name = "i")
        public long id;
    }

    @MessageAction(action = RPCAction.viewActivityDetail)
    public static class Response extends ResponseMessage {
        @MessageField(name = "dsc", comments = "活动详情")
        public String desc;

        @MessageField(name = "r_s", comments = "规则描述，1009类型活动会使用")
        public String ruleStr;

        @MessageField(name = "bv", comments = "1009类型兑换活动显示控制字段,1:开,0:关")
        public int btnVisiable;

        @MessageField(name = "rwd")
        public List<Reward> rewards = Lists.newArrayList(); // 奖励

        @MessageField(name = "rwd_ot1")
        public List<ViewActivityRankRewards> cycleRewardsTotal = Lists.newArrayList();//

        @MessageField(name = "rwd_ot2")
        public List<ViewActivityRankRewards> cycleRewardsSub = Lists.newArrayList();//

        @MessageField(name = "r_details")
        public MessageBase rewardDetail;

        @MessageField(name = "url")
        public String url;
    }
}
