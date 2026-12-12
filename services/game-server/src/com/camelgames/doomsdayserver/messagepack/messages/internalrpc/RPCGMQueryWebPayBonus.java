package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCGMQueryWebPayBonus {
    @MessageAction(action = RPCAction.gmQueryWebPayBonus)
    public static class Request extends RequestMessage {
        @MessageField(name = "uid")
        public long userId;
    }

    @MessageAction(action = RPCAction.gmQueryWebPayBonus)
    public static class Response extends ResponseMessage {
        @MessageField(name = "g")
        public List<Integer> gids = Lists.newArrayList();

    }
}
