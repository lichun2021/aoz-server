package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGetAlliBattleReport {
    @MessageAction(action = RPCAction.getAlliBattleReport)
    public static class Request extends AlliBattleRequestMessage {
        @MessageField(name = "id")
        public long id;

        @Override
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.getAlliBattleReport)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "report")
        public BattleData battleReport;
    }
}
