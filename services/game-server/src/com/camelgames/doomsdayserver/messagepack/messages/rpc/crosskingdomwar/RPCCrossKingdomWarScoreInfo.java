package com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCrossKingdomWarScore;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCrossKingdomWarScoreInfo {

    @MessageAction(action = RPCAction.crossKingdomWarScoreInfo)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "wid")
        public Long warId;
    }

    @MessageAction(action = RPCAction.crossKingdomWarScoreInfo)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "score_info")
        public ViewCrossKingdomWarScore scoreInfo;

        @MessageField(name = "inr", client = false)
        public RPCCrossKingdomWarScoreInfo.Request innerReq;
    }

}
