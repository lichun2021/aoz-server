package com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBattleTroop;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSTWarJoinInternal {

    @MessageAction(action = RPCAction.STWarJoinInternal, internal = true)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "war")
        public long warId;

        @MessageField(name = "x")
        public int x;

        @MessageField(name = "y")
        public int y;
    }

    @MessageAction(action = RPCAction.STWarJoinInternal, internal = true)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inr", client = false)
        public RPCSTWarJoinInternal.Request innerReq;

        @MessageField(name = "abs", client = false)
        public List<ViewAllianceBattleTroop> allianceBattles;

    }

}
