package com.camelgames.doomsdayserver.messagepack.messages.rpc.grouppurchasing;

import com.camelgames.doomsdayserver.grouppurchasing.view.ViewGroupPurchasingPersonalInfo;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGroupPurchasingGetLotteryReward {
    @MessageAction(action = RPCAction.groupPurchasingGetLotteryReward)
    public static class Request extends RequestMessage {
    }
    
    @MessageAction(action = RPCAction.groupPurchasingGetLotteryReward)
    public static class Response extends ResponseMessage {
        @MessageField(name = "p")
        public ViewGroupPurchasingPersonalInfo personal;
    }
}
