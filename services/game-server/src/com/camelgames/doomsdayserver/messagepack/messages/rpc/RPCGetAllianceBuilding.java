package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBuilding;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGetAllianceBuilding {

    @MessageAction(action = RPCAction.getAllianceBuilding)
    public static class Request extends RequestMessage {
        @MessageField(name = "bid")
        public long buildingId;

        @Override
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.getAllianceBuilding)
    public static class Response extends ResponseMessage {
        @MessageField(name = "building")
        public ViewAllianceBuilding building;
    }
}
