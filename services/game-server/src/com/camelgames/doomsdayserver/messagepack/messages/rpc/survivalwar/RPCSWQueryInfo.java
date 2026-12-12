package com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar;

import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarAlliRewardConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarUserRewardConf;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRankInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewStageReward;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurvivalWarFightTime;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurvivalWarRoundInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.survivalwar.ViewSurvivalWarGoal;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCSWQueryInfo {
    @MessageAction(action = RPCAction.swQueryInfo)
    public static class Request extends RequestMessage {
        
    }

    @MessageAction(action = RPCAction.swQueryInfo)
    public static class Response extends ResponseMessage {
        @MessageField(name = "confs", comments = "活动参数")
        public List<Integer> confs;
        @MessageField(name = "ladder_s", comments = "个人段位分")
        public Integer ladderXp;
        @MessageField(name = "alli_ladder_s", comments = "联盟段位分")
        public Integer alliLadderXp;
        @MessageField(name = "round_info", comments = "轮次信息")
        public ViewSurvivalWarRoundInfo viewRoundInfos;
        @MessageField(name = "schedule", comments = "赛程信息")
        public List<ViewSurvivalWarRoundInfo> viewSchedule;
        @MessageField(name = "join", comments = "参赛资格")
        public boolean join;
        @MessageField(name = "view_f_time", comments = "参赛时间选项(N选2)")
        public List<ViewSurvivalWarFightTime> viewFightTime;
        @MessageField(name = "bd", comments = "top3跑马信息")
        public ViewRankInfo broadcastUserRank;
        @MessageField(name = "s_r", comments = "充值阶段奖励")
        public List<ViewStageReward> stageRewards;
        @MessageField(name = "b_rec", comments = "战斗记录入口")
        public List<MessageBase> battleRecord;
        @MessageField(name = "alli_total_rank", comments = "所有服务器联盟段位分TOP100")
        public ViewRankInfo allianceTotalRank;
        @MessageField(name = "user_r_c", comments = "个人段位奖励")
        public List<SurvivalWarUserRewardConf> swUserRewardConfs;
        @MessageField(name = "alli_r_c", comments = "联盟段位奖励")
        public List<SurvivalWarAlliRewardConf> swAlliRewardConfs;
        @MessageField(name = "pay_s_r", comments = "礼包阶段奖励")
        public List<ViewStageReward> paymentStageRewards;
        @MessageField(name = "user_s_r", comments = "个人积分阶段奖励")
        public List<ViewSurvivalWarGoal> userStageReward;
        @MessageField(name = "j_w_t",comments = "今天是否参与过战斗")
        public Boolean joinWarToday;
        @MessageField(name = "ch_t")
        public Boolean chooseTime;
        @MessageField(name = "l_w_user_rank", comments = "上一轮的TOP3")
        public ViewRankInfo lastWarUserRank;
        @MessageField(name = "l_w_id")
        public long lastWarId;
        @MessageField(name = "k_sc")
        public Integer killScore;
        @MessageField(name = "in_sc")
        public Integer inspireScore;
        @MessageField(name = "item_sc")
        public Integer itemScore;
        @MessageField(name = "air_sc")
        public Integer airdropScore;
    }
}
