package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAlliBattleAddMarchingTroop {
    @MessageAction(action = RPCAction.alliBattleAddMarch)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "troop")
        public BattleTroopData marchingTroop;
        @MessageField(name = "bid")
        public long battleId;
    }
}
