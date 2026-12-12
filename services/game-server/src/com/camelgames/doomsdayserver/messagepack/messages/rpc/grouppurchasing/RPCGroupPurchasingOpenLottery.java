package com.camelgames.doomsdayserver.messagepack.messages.rpc.grouppurchasing;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGroupPurchasingOpenLottery {
    @MessageAction(action = RPCAction.groupPurchasingOpenLottery)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "act_id", client = false)
        public Long actId;
        @MessageField(name = "debug", client = false)
        public Boolean debug;
    }

    @MessageAction(action = RPCAction.groupPurchasingOpenLottery)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "l")
        public String lottery;
        @MessageField(name = "b")
        public Boolean bonus;
        @MessageField(name = "inr", client = false)
        public RPCGroupPurchasingOpenLottery.Request innerReq;
    }
}
