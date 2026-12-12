package com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRankUserInfo;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSWQueryUserRank {
    @MessageAction(action = RPCAction.swQueryUserRank)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "id")
        public long warId;
    }
    
    @MessageAction(action = RPCAction.swQueryUserRank)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inner_req", client = false)
        public RPCSWQueryUserRank.Request innerReq;
        @MessageField(name = "rank", comments = "小组个人排名")
        public ViewRankUserInfo viewRankInfo;
    }
}