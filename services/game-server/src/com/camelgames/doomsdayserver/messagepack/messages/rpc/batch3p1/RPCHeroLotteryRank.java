package com.camelgames.doomsdayserver.messagepack.messages.rpc.batch3p1;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

/**
 * AOZ 1.3.885 AdjutantLottery Rank (副官抽取排行榜) RPC Message Definition.
 * Official action ID: 930133.
 * (930130-930132 remain registered in HeroLotteryActivityHandler.)
 */
public class RPCHeroLotteryRank {

    @MessageAction(action = RPCAction.heroLotteryRank)
    public static class RankRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.heroLotteryRank)
    public static class RankResponse extends ResponseMessage {
        @MessageField(name = "r")
        public List<ViewUserSimple> ranks;

        @MessageField(name = "mr")
        public ViewUserSimple selfRank;
    }
}
