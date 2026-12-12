package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCrossWarTruce {

    @MessageAction(action = RPCAction.crossWarTruce)
    public static class Request extends AlliBattleRequestMessage {
        @MessageField(name = "time")
        public Integer time;

        @MessageField(name = "is_al", client = false)
        public boolean isAllianceLeader;
    }

    @MessageAction(action = RPCAction.crossWarTruce)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "time")
        public Integer time;
    }

}
