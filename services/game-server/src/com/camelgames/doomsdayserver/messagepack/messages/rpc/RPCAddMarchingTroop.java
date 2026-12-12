package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAddMarchingTroop {
    @MessageAction(action = RPCAction.addMarchingTroop)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "troop")
        public BattleTroopData marchingTroop;
        @MessageField(name = "bid")
        public long battleId;
    }
}
