package com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRankAlliInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRankUserInfo;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSWGetAllianceRecordRank {
    @MessageAction(action = RPCAction.swGetAllianceRecordRank)
    public static class Request extends RequestMessage {
        @MessageField(name = "w")
        public long warId;
    }

    @MessageAction(action = RPCAction.swGetAllianceRecordRank)
    public static class Response extends ResponseMessage {
        @MessageField(name = "ar", comments = "小组联盟排名")
        public ViewRankAlliInfo alliances;
        @MessageField(name = "ur", comments = "小组个人排名")
        public ViewRankUserInfo users;
    }
}
