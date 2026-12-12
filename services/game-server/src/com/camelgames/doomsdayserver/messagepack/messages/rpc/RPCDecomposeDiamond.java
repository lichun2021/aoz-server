package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCDecomposeDiamond {

    @MessageAction(action = RPCAction.decomposeDiamond)
    public static class Request extends RequestMessage {
        @MessageField(name = "id")
        public List<Long> diamonds = Lists.newArrayList();
    }

}
