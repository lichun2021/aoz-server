package com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.royalwar.view.ViewRWRank;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCRWQueryRankInMap {
    @MessageAction(action = RPCAction.rwQueryRankInMap)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "war_id", client = false)
        public long warId;
    }

    @MessageAction(action = RPCAction.rwQueryRankInMap)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inner_req", client = false)
        public RPCRWQueryRankInMap.Request innerReq;
        @MessageField(name = "t_r")
        public ViewRWRank totalRank;
        @MessageField(name = "f_r")
        public ViewRWRank fightRank;
    }
}
