package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCQueryDiligence {

    @MessageAction(action = RPCAction.queryDiligence)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.queryDiligence)
    public static class Response extends ResponseMessage {

        @MessageField(name = "total")
        public Integer totalValue;

        @MessageField(name = "ds")
        public List<Integer> diligences = Lists.newArrayList();
        
        @MessageField(name = "s_s")
        public List<Integer> stepStatus = Lists.newArrayList();

    }

}
