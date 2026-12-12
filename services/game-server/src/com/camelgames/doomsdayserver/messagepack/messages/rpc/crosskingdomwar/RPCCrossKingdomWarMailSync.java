package com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCCrossKingdomWarMailSync {

    @MessageAction(action = RPCAction.crossKingdomWarMailSync, internal = true)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "mids")
        public List<Long> mailIds = Lists.newArrayList();
    }

}
