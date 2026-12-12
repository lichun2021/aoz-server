package com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCUpgradeUnrivaledTalent {
    @MessageAction(action = RPCAction.upgradeUnrivaledTalent)
    public static class Request extends RequestMessage {
        @MessageField(name = "id")
        public int id;
    }
}
