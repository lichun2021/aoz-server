package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewHeroLotteryItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewStageReward;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCHeroLotteryInfo {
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
    }
}
