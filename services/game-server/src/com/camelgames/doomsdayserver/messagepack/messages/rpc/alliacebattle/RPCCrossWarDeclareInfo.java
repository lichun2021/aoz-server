package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCrossWarDeclareInfo {

    @MessageAction(action = RPCAction.crossWarDeclareInfo)
    public static class Request extends AlliBattleRequestMessage {
        @MessageField(name = "d_id")
        public Long declareId;
    }

    @MessageAction(action = RPCAction.crossWarDeclareInfo)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "w")
        public ViewAlliance war;
    }

}
