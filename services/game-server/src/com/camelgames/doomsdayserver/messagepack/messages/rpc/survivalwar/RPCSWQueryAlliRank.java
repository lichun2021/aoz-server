package com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRankAlliInfo;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSWQueryAlliRank {
    @MessageAction(action = RPCAction.swQueryAlliRank)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "id")
        public long warId;
        @MessageField(name = "alli_id", client = false)
        public long allianceId;
    }

    @MessageAction(action = RPCAction.swQueryAlliRank)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inner_req", client = false)
        public RPCSWQueryAlliRank.Request innerReq;
        @MessageField(name = "rank", comments = "小组联盟排名")
        public ViewRankAlliInfo viewRankInfo;
    }
}