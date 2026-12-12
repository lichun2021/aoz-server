package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAlliBattleDeleteMarchingTroop {
    @MessageAction(action = RPCAction.alliBattleDeleteMarch)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "id")
        public long troopId;
        @MessageField(name = "bid")
        public long battleId;
    }

}
