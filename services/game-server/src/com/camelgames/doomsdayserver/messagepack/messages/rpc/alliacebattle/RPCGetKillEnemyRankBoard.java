package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGetKillEnemyRankBoard {

    @MessageAction(action = RPCAction.getKillEnemyRankBoard)
    public static class Request extends AlliBattleRequestMessage {

        @MessageField(name = "war_id")
        public long warId;

    }

    @MessageAction(action = RPCAction.getKillEnemyRankBoard)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "r")
        public List<ViewUserSimple> ranks = Lists.newArrayList();

        @MessageField(name = "s")
        public ViewUserSimple selfRank;
    }

}
