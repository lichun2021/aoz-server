package com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCrossKingdomWarXpRank;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCCrossKingdomWarXpRank {

    @MessageAction(action = RPCAction.crossKingdomWarXpRank)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.crossKingdomWarXpRank)
    public static class Response extends ResponseMessage {
        @MessageField(name = "r")
        public List<ViewCrossKingdomWarXpRank> ranks = Lists.newArrayList();
        @MessageField(name = "rank")
        public Integer rank;
    }

}
