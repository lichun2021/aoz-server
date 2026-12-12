package com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCSWSyncTerriScore {
    @MessageAction(action = RPCAction.syncTerriScore)
    public static class Request extends CrossRequestMessage {
    }
    
    @MessageAction(action = RPCAction.syncTerriScore)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "war_id")
        public Long warId;
        @MessageField(name = "v_alli")
        public List<ViewAlliance> alliScore;
    }
}