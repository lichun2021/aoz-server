package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.InCityWarActivityRankConf;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.FeedBoxActSubTaskConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEnhanceChip;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewInCityWarActivityLevelReward;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCQueryInCityWarActivity {
    @MessageAction(action = RPCAction.queryInCityWarActivity)
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.queryInCityWarActivity)
    public static class Response extends ResponseMessage {
        @MessageField(name = "l_t", comments = "还有多久结束,单位是秒")
        public Integer leftTime;
        
        @MessageField(name = "c_lv", comments = "参加活动需要的城市等级")
        public Integer cityLevel;

        @MessageField(name = "f_c", comments = "还剩的战斗次数，如果没有的话需要购买")
        public Integer remainFightCount;

        @MessageField(name = "w_lv", comments = "武器等级")
        public Integer weaponLevel;

        @MessageField(name = "w_xp", comments = "武器经验")
        public Integer weaponExp;

        @MessageField(name = "b_s", comments = "自己活动最好成绩")
        public Integer bestScore;

        @MessageField(name = "t_b_s", comments = "当天最好成绩")
        public Integer todayBestScore;

        @MessageField(name = "t_b_s_r", comments = "当天最好成绩能够获得的奖励")
        public List<Reward> todayBestScoreRewards;

        @MessageField(name = "s_r", comments = "自己的活动排名,有刷新延迟，可能为空")
        public Integer selfRank;

        @MessageField(name = "r", comments = "分区排名,有刷新延迟")
        public List<ViewUserSimple> ranks = Lists.newArrayList();

        @MessageField(name = "r_c", comments = "可领取的上次活动回收的零件数目,如果为空或者为0表示没有或者已经完成回收")
        public Integer refundCount;

        @MessageField(name = "sub_tasks", comments = "道具的获取途径多条跳转，结构和培养宝箱相同")
        public List<FeedBoxActSubTaskConf> subTasks = Lists.newArrayList();

        @MessageField(name = "st2", comments = "道具的获取途径多条跳转，结构和培养宝箱相同")
        public List<FeedBoxActSubTaskConf> subTasks2 = Lists.newArrayList();
        @MessageField(name = "st3", comments = "道具的获取途径多条跳转，结构和培养宝箱相同")
        public List<FeedBoxActSubTaskConf> subTasks3 = Lists.newArrayList();
        @MessageField(name = "st4", comments = "道具的获取途径多条跳转，结构和培养宝箱相同")
        public List<FeedBoxActSubTaskConf> subTasks4 = Lists.newArrayList();

        @MessageField(name = "rank_conf", comments = "排名奖励预览")
        public List<InCityWarActivityRankConf> rankConfs = Lists.newArrayList();

        @MessageField(name = "et_r_s",comments= "精英怪级别剩余活动时间")
        public int etRemainSeconds;

        @MessageField(name = "exp", comments = "核心芯片经验值")
        public Integer exp;

        @MessageField(name = "p", comments = "核心芯片当前点数值")
        public Integer point;

        @MessageField(name = "lv", comments = "核心芯片当前等级")
        public Integer level;

        @MessageField(name = "e_c_s", comments = "强化芯片列表")
        public List<ViewEnhanceChip> enhanceChipList;

        @MessageField(name = "r_b_c", comments = "城内站剩余的可购买次数")
        public Integer remainBuyCount;

        @MessageField(name = "i_f_n_g", comments = "城内站是否完成了引导")
        public Boolean isFinishNoviceGuidance;
        @MessageField(name = "l_r", comments = "等级奖励")
        public List<ViewInCityWarActivityLevelReward> levelRewardConfList;
    }

}
