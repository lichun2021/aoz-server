package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCDecomposePaper {

    @MessageAction(action = RPCAction.decomposePaper)
    public static class Request extends RequestMessage {
        @MessageField(name = "papers")
        public List<Integer> papers = Lists.newArrayList();
    }

}
