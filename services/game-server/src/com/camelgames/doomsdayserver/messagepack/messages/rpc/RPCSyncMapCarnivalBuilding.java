package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ForwardableRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapNode;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSyncMapCarnivalBuilding {

    @MessageAction(action = RPCAction.syncMapCarnivalBuilding)
    public static class Request extends ForwardableRequestMessage {
        @MessageField(name = "nodeId", required = true)
        public long nodeId;
        
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.syncMapCarnivalBuilding)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "mapNode")
        public ViewMapNode buildingData;
    }
}
