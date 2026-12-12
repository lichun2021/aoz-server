package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCCrossWarScoreRankBoard {

    @MessageAction(action = RPCAction.crossWarScoreRankBoard)
    public static class Request extends AlliBattleRequestMessage {

        @MessageField(name = "s")
        public Integer star; // 0:星球排名 1:全球排名

    }

    @MessageAction(action = RPCAction.crossWarScoreRankBoard)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "r")
        public List<ViewAlliance> ranks = Lists.newArrayList();

        @MessageField(name = "s")
        public Integer selfRank;
    }

}
