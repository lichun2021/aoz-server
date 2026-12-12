package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSendAlliBattleQuickFightResult {
    @MessageAction(action = RPCAction.sendAlliBattleQuickFightResult)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "nid")
        public long confNodeId;
        @MessageField(name = "w")
        public boolean attackerWin;
        @MessageField(name = "tid")
        public long troopId;
    }

}
