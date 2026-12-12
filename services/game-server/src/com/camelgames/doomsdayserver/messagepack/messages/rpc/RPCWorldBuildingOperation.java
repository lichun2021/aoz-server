package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.GameEnums.BuildingOperationType;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCWorldBuildingOperation {

    @MessageAction(action = RPCAction.worldBuildingOperation)
    public static class Request extends RequestMessage {
        @MessageField(name = "node_t", required = true)
        public Integer nodeType;
        @MessageField(name = "type", required = true)
        public BuildingOperationType type;
        @MessageField(name = "id", required = false)
        public Long id;
        @MessageField(name = "x", required = false)
        public int x;
        @MessageField(name = "y", required = false)
        public int y;
        @MessageField(name = "mojo")
        public Boolean useMojo;
        @MessageField(name = "uap")
        public Boolean useAlliancePoint;
    }

}