package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSendQuickFightBattleResult {

    @MessageAction(action = RPCAction.sendQuickFightBattleResult)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "x")
        public int x;
        @MessageField(name = "y")
        public int y;
        @MessageField(name = "w")
        public boolean attackerWin;
        @MessageField(name = "tid")
        public long troopId;
    }
 
}
