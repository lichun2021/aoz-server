package com.camelgames.doomsdayserver.messagepack.messages.rpc.grouppurchasing;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGroupPurchasingLotteryResult {
    @MessageAction(action = RPCAction.groupPurchasingLotteryResult)
    public static class Request extends RequestMessage {
    }
    
    @MessageAction(action = RPCAction.groupPurchasingLotteryResult)
    public static class Response extends ResponseMessage {
        @MessageField(name = "f")
        public List<ViewUserSimple> first = Lists.newArrayList();
        @MessageField(name = "s")
        public List<ViewUserSimple> second = Lists.newArrayList();
        @MessageField(name = "t")
        public List<ViewUserSimple> third = Lists.newArrayList();
    }
}
