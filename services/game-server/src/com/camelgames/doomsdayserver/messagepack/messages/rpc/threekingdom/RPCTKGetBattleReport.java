package com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTKGetBattleReport {

    @MessageAction(action = RPCAction.tkGetBattleReport, comments = "获取战斗录像")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "id")
        public long id;

        @Override
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.tkGetBattleReport)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "report")
        public BattleData battleReport;
    }

}
