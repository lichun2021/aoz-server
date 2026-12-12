package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
public class RPCGetBattleResult {
    @MessageAction(action = RPCAction.getBattleResult)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "a_w")
        public boolean attackerWin;
        @MessageField(name = "bid")
        public long battleId;
    }
}
