package com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSTWarLeaveInternal {

    @MessageAction(action = RPCAction.STWarLeaveInternal, internal = true)
    public static class Request extends CrossRequestMessage {

    }

    @MessageAction(action = RPCAction.STWarLeaveInternal, internal = true)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inr", client = false)
        public RPCSTWarLeaveInternal.Request innerReq;

        @MessageField(name = "abs", client = false)
        public List<Long> allianceBattles;
    }

}
