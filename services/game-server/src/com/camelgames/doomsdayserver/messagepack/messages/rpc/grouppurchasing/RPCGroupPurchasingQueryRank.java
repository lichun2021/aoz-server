package com.camelgames.doomsdayserver.messagepack.messages.rpc.grouppurchasing;

import com.camelgames.doomsdayserver.grouppurchasing.view.ViewGroupPurchasingAllianceRank;
import com.camelgames.doomsdayserver.grouppurchasing.view.ViewGroupPurchasingPersonalRank;
import com.camelgames.doomsdayserver.grouppurchasing.view.ViewGroupPurchasingServerRank;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGroupPurchasingQueryRank {
    @MessageAction(action = RPCAction.groupPurchasingQueryRank)
    public static class Request extends RequestMessage {
        @MessageField(name = "t")
        public int type;
    }

    @MessageAction(action = RPCAction.groupPurchasingQueryRank)
    public static class Response extends ResponseMessage {
        @MessageField(name = "p")
        public ViewGroupPurchasingPersonalRank personal;
        @MessageField(name = "a")
        public ViewGroupPurchasingAllianceRank alliance;
        @MessageField(name = "s")
        public ViewGroupPurchasingServerRank server;
        
    }
}
