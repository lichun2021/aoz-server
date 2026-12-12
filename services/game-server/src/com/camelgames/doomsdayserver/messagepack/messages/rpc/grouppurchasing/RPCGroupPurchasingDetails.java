package com.camelgames.doomsdayserver.messagepack.messages.rpc.grouppurchasing;

import java.util.List;

import com.camelgames.doomsdayserver.grouppurchasing.view.ViewGroupPurchasingScoreRank;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGroupPurchasingDetails {
    @MessageAction(action = RPCAction.groupPurchasingScoreDetails)
    public static class Request extends RequestMessage {
        @MessageField(name = "t", comments = "1:alliance, 2:server")
        public int type;
    }
    
    @MessageAction(action = RPCAction.groupPurchasingScoreDetails)
    public static class Response extends ResponseMessage {
        @MessageField(name = "r")
        public List<ViewGroupPurchasingScoreRank> rank;
        @MessageField(name = "mr")
        public Integer myRank;
    }
}
