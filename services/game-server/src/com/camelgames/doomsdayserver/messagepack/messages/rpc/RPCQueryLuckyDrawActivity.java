package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityRankReward;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewDrawItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLuckyDrawReward;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShowRatio;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCQueryLuckyDrawActivity {

    @MessageAction(action = RPCAction.queryLuckyDrawActivity)
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.queryLuckyDrawActivity)
    public static class Response extends ResponseMessage {
        @MessageField(name = "items")
        public List<ViewDrawItem> drawItems;

        @MessageField(name = "cost")
        public Reward cost; //当前步骤的消耗

        @MessageField(name = "need_s_c", comments = "<=0时解锁第二组奖励")
        public Integer needSpecialCount;

        @MessageField(name = "need_s_c_conf", comments = "还需n次可解锁第二组自选大奖")
        public Integer needSpecialCountConf;

        @MessageField(name = "h_s")
        public Boolean hasSpecial; //大奖是否已经选择

        @MessageField(name = "s_r")
        public List<ViewLuckyDrawReward> specialRewards; //大奖的可选列表，只有在h_s=false的时候才有意义

        //大奖当前剩余数量的限制，和上面的s_r的下标一一对应，其中，-1表示没有任何限制
        //客户端只有在满足 s_r[i].c <= s_l[i] or s_l[i]==-1 的情况下才能选择对应的大奖
        @MessageField(name = "s_l")
        public List<Integer> specialLimits;

        @MessageField(name = "r_rwd")
        public List<ActivityRankReward> rankRewards = Lists.newArrayList(); // 排名奖励

        @MessageField(name = "h_t")
        public String helpText; // 帮助文本

        @MessageField(name = "c_id")
        public Integer connectEventId; //关联活动的

        @MessageField(name = "finish", comments = "当finish=true的时候表示活动已经结束，当finish=false或者为空的时候表示活动没有结束")
        public Boolean finish;

        @MessageField(name = "ranks", comments = "当活动已经结束的时候传排行榜数据")
        public List<MessageBase> ranks = Lists.newArrayList();

        @MessageField(name = "s", comments = "当活动已经结束的时候传自己的排行数据，如果为空表示没有排行")
        public MessageBase selfRank;
        
        @MessageField(name="show", comments="概率公示")
        public String probShow;
        
        @MessageField(name = "s_ratio", comments = "奖励概率公示")
        public List<ViewShowRatio> viewShowRatioList;
    }

}
