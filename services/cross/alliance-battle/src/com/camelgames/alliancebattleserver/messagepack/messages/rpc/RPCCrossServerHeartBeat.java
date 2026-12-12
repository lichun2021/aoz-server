package com.camelgames.alliancebattleserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCrossServerHeartBeat {

    @MessageAction(action = RPCAction.crossHeartBeat)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "connector_id")
        public int connectorId;
    }

    @MessageAction(action = RPCAction.crossHeartBeat)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "server_id")
        public int serverId;

        @MessageField(name = "connector_id")
        public int connectorId;
    }

}
