package com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCrossKingdomWarHistoryDetail;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCCrossKingdomWarHistory {

    @MessageAction(action = RPCAction.crossKingdomWarHistory)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.crossKingdomWarHistory)
    public static class Response extends ResponseMessage {
        @MessageField(name = "h_l")
        public List<ViewCrossKingdomWarHistoryDetail> list = Lists.newArrayList();
    }

}
