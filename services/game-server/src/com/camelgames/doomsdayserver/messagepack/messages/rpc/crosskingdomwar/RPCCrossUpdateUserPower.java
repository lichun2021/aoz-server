package com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCrossUpdateUserPower {
    @MessageAction(action = RPCAction.crossUpdateUserPower, internal = true)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "p")
        public int power;
    }
}
