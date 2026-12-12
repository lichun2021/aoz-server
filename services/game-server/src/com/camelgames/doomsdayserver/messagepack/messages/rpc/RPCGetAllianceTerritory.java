package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGetAllianceTerritory {

    @MessageAction(action = RPCAction.getAllianceTerritory)
    public static class Request extends RequestMessage {
        @MessageField(name = "allianceId", required = true)
        public Long allianceId;

        @Override
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.getAllianceTerritory)
    public static class Response extends ResponseMessage {
        @MessageField(name = "nodes")
        public List<Integer> nodes = new ArrayList<Integer>();
    }
}
