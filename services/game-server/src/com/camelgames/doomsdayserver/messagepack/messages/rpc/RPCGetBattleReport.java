package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGetBattleReport {
    @MessageAction(action = RPCAction.getBattleReport)
    public static class Request extends RequestMessage {
        @MessageField(name = "id")
        public long id;

        @Override
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.getBattleReport)
    public static class Response extends ResponseMessage {
        @MessageField(name = "report")
        public BattleData battleReport;
    }
}
