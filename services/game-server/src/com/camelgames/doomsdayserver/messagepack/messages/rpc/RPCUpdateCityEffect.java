package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCUpdateCityEffect {
    @MessageAction(action = RPCAction.crossUpdateCityEffect, internal = true)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "uid", client = false)
        public long updateUserId;
    }
}
