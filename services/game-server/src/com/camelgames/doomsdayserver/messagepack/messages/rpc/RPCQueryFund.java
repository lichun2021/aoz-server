package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFund;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCQueryFund {

    @MessageAction(action = RPCAction.queryFund)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.queryFund)
    public static class Response extends ResponseMessage {
        @MessageField(name = "f")
        public List<ViewFund> funds = Lists.newArrayList();
        @MessageField(name = "b")
        public Integer buy;
    }

}
