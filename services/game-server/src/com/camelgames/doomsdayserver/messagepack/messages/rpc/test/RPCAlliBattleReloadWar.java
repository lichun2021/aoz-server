package com.camelgames.doomsdayserver.messagepack.messages.rpc.test;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAlliBattleReloadWar {
    @MessageAction(action = RPCAction.alliBattleReloadWar, internal = true)
    public static class Request extends AlliBattleRequestMessage {
        @MessageField(name = "war_id")
        public long warId;

    }
}
