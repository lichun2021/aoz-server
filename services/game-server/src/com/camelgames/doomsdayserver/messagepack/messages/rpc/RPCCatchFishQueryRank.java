package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityRankReward;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCatchFishRank;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCatchFishQueryRank {

    @MessageAction(action = RPCAction.catchFishQueryRank)
    public static class Request extends RequestMessage {
        
    }
    
    @MessageAction(action = RPCAction.catchFishQueryRank)
    public static class Response extends ResponseMessage {
        @MessageField(name = "c_r", comments = "跨服排行榜")
        public List<ViewCatchFishRank> crossRanks;
        @MessageField(name = "s_c_r", comments = "玩家在跨服排行榜的位置，没有则返回null")
        public ViewCatchFishRank selfCrossRank;
        @MessageField(name = "s", comments = "当前的积分")
        public int score;
        @MessageField(name = "s_l", comments = "上榜所需的最低积分")
        public int scoreLimit;
        @MessageField(name = "r_l", comments = "奖励列表")
        public List<ActivityRankReward> rewardList;
        @MessageField(name = "o_t", comments = "偷鱼开启时间")
        public int stealFishOpenTime;
    }
}
