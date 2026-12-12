package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGetBattleFieldWarId {
    @MessageAction(action = RPCAction.getBattleFieldWarId)
    public static class Request extends AlliBattleRequestMessage {
        @MessageField(name = "aid")
        public Long allianceId;

        @MessageField(name = "start_time")
        public Long startTime;

        @MessageField(name = "finish_time")
        public Long finishTime;
    }

    @MessageAction(action = RPCAction.getBattleFieldWarId)
    public static class Response extends AlliBattleResponseMessage {

        @MessageField(name = "wid")
        public Long warId;

    }

}
