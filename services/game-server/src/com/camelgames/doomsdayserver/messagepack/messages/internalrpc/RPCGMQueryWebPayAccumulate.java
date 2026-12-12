package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.accumulatewebactivity.ViewAccumulateWeb;
import com.camelgames.doomsdayserver.messagepack.messages.view.accumulatewebactivity.ViewAccumulateWebItem;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCGMQueryWebPayAccumulate {

    @MessageAction(action = RPCAction.gmQueryAccumulateWebPay, internal = true)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.gmQueryAccumulateWebPay, internal = true)
    public static class Response extends ResponseMessage {

        @MessageField(name = "ac_w")
        public List<ViewAccumulateWeb> accumulateWebList = Lists.newArrayList();

        @MessageField(name = "ac_wi")
        public List<ViewAccumulateWebItem> accumulateWebItemList = Lists.newArrayList();
    }

}
