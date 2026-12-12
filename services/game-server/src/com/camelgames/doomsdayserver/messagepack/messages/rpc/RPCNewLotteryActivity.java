package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.bean.activity.common.NewLotteryActivityConf.NewLotteryBonus;
import com.camelgames.doomsdayserver.configs.NewLotteryActivityPoolConf;
import com.camelgames.doomsdayserver.configs.NewLotteryActivityRankConf;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewNewLotteryBox;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShowRatio;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCNewLotteryActivity {
    
    @MessageAction(action = RPCAction.newLotteryActivity)
    public static class Request extends RequestMessage {
        @MessageField(name = "aid")
        public Long activityId;
    }
    
    @MessageAction(action = RPCAction.newLotteryActivity)
    public static class Response extends ResponseMessage {
        @MessageField(name = "t_l", comments = "距活动结束的时间，单位秒")
        public long timeLeft;
        
        @MessageField(name = "f_t", comments = "免费次数")
        public int freeTimes;
        
        @MessageField(name = "cost", comments = "抽奖消耗道具的gid")
        public int costGid;
        
        @MessageField(name="lm", comments = "幸运值的上限，到了必出大奖，并幸运值归零")
        public int luckMax;
        
        @MessageField(name = "cnt", comments = "该玩家累计抽奖次数")
        public int totalCount;
        
        @MessageField(name = "lk", comments = "幸运值")
        public int luck;
        
        @MessageField(name = "pol", comments = "奖池")
        public List<NewLotteryActivityPoolConf> pool;
        
        @MessageField(name = "box", comments = "抽奖次数的宝箱奖励")
        public List<ViewNewLotteryBox> boxRewards;
        
        @MessageField(name = "r_s", comments = "宝箱的领取情况，0=未达到, 1=已达到未领取, 2=已领取")
        public List<Integer> boxRewardStatus;
        
        @MessageField(name = "lo_r", comments = "本服排行榜奖励")
        public List<NewLotteryActivityRankConf> localRankRewards;
        
        @MessageField(name = "cr_r", comments = "跨服排行榜奖励")
        public List<NewLotteryActivityRankConf> crossRankRewards;
        
        @MessageField(name = "rec", comments = "最近中大奖的记录")
        public List<MessageBase> bigRewardRecord;
        
        @MessageField(name = "ls", comments = "本服排行榜的大奖皮肤gid")
        public int localSkinGid;
        
        @MessageField(name = "lsl", comments = "本服排行榜的大奖皮肤的等级")
        public int localSkinLevel;
        
        @MessageField(name = "cs", comments = "跨服排行榜的大奖皮肤的gid")
        public int crossSkinGid;
        
        @MessageField(name = "csl", comments = "跨服排行榜的大奖皮肤的等级")
        public int crossSkinLevel;
        
        @MessageField(name = "cr_m", comments = "跨服榜上榜所需的最低次数")
        public int crossBoardMin;
        
        @MessageField(name = "show", comments = "概率公示")
        public String probShow;

        @MessageField(name = "bonuses", comments = "自选大奖配置")
        public List<NewLotteryBonus> bonuses = Lists.newArrayList();

        @MessageField(name = "ch_b", comments = "0是还未选择")
        public Integer bonus;

        @MessageField(name = "s_ratio", comments = "奖励概率公示")
        public List<ViewShowRatio> showRatioList;
    }
}
