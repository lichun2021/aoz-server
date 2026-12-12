package com.camelgames.doomsdayserver.messagepack.messages.rpc.grouppurchasing;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGroupPurchasingTestRefresh {

    @MessageAction(action = RPCAction.groupPurchasingTestRefreshEntity)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "act_id", client = false)
        public Long actId;
    }
}
