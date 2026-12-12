package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewHeroLotteryItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewStageReward;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCHeroLotteryTurnTable {
    @MessageAction(action = RPCAction.heroLotteryTurnTable)
    public static class Request extends RequestMessage {
        @MessageField(name = "n", comments = "n连抽")
        public int num;
    }

    @MessageAction(action = RPCAction.heroLotteryTurnTable)
    public static class Response extends ResponseMessage {
        @MessageField(name = "v_r")
        public List<ViewHeroLotteryItem> viewRewards;
        @MessageField(name = "r")
        public List<Reward> rewards;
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
        @MessageField(name = "tip")
        public boolean tip;
    }
}
