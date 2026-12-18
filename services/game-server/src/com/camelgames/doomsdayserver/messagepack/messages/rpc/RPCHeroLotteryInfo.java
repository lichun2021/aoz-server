package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewHeroLotteryItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewStageReward;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCHeroLotteryInfo {
    public static class ViewHeroLotteryRankReward extends MessageBase {
        @MessageField(name = "s_ind")
        public Integer startIndex;
        @MessageField(name = "e_ind")
        public Integer endIndex;
        @MessageField(name = "rwd")
        public List<Reward> rewards;
    }

    @MessageAction(action = RPCAction.heroLotteryInfo)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.heroLotteryInfo)
    public static class Response extends ResponseMessage {
        @MessageField(name = "coin_c")
        public Integer coinCount;
        @MessageField(name = "free_coin_c")
        public Integer freeCoinCount;
        @MessageField(name = "c", comments = "抽奖总次数")
        public Integer count;
        @MessageField(name = "s_r", comments = "阶段奖励")
        public List<ViewStageReward> stageRewards;
        @MessageField(name = "curr_s", comments = "当前所处阶段")
        public Integer currentStage;
        @MessageField(name = "v_r")
        public List<ViewHeroLotteryItem> viewRewards;
        @MessageField(name = "h_gid")
        public Integer heroGid;
        @MessageField(name = "tip")
        public boolean tip;
        @MessageField(name = "r_l", comments = "排行奖励列表")
        public List<ViewHeroLotteryRankReward> rankRewards;
        @MessageField(name = "rmc", comments = "上榜最低次数")
        public Integer rankMinCount;
        @MessageField(name = "rl", comments = "榜单人数上限")
        public Integer rankLimit;
    }
}
