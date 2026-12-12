package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWebPaymentPack;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCGmWebPaymentPackBuyCount {

    @MessageAction(action = RPCAction.gmWebPaymentPackBuyCount, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "u_id")
        public Long userId;
    }

    @MessageAction(action = RPCAction.gmWebPaymentPackBuyCount, internal = true)
    public static class Response extends ResponseMessage {
        @MessageField(name = "v_p")
        public List<ViewWebPaymentPack> viewPack = Lists.newArrayList();
    }
}
