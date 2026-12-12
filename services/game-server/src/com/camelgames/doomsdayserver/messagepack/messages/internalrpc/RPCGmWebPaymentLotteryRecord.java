package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWebPaymentLottery;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCGmWebPaymentLotteryRecord {

    @MessageAction(action = RPCAction.gmWebPaymentLotteryRecord, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "u_id")
        public Long userId;
    }

    @MessageAction(action = RPCAction.gmWebPaymentLotteryRecord, internal = true)
    public static class Response extends ResponseMessage {
        @MessageField(name = "v_l")
        public List<ViewWebPaymentLottery> viewLottery = Lists.newArrayList();
    }
}
