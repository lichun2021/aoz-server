package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGmRecycleUserResource {

    @MessageAction(action = RPCAction.gmRecycleUserResource, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "uids")
        public List<Long> userIds = Lists.newArrayList();
    }
}
