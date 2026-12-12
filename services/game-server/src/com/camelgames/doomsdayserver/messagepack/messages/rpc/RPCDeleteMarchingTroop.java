package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
public class RPCDeleteMarchingTroop {
    @MessageAction(action = RPCAction.deleteMarchingTroop)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "id")
        public long troopId;
        @MessageField(name = "bid")
        public long battleId;
    }
}
