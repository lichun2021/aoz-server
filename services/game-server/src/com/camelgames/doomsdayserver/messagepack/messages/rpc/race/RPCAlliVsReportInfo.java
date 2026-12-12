package com.camelgames.doomsdayserver.messagepack.messages.rpc.race;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAlliVsReportInfo {

    @MessageAction(action = RPCAction.alliVsReportInfo)
    public static class Request extends AlliBattleRequestMessage {
        @MessageField(name = "rid")
        public Long reportId;

        @Override
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.alliVsReportInfo)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "report")
        public BattleData battleReport;
    }

}
