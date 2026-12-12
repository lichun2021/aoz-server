package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCBuildingHarvest {
    @MessageAction(action = RPCAction.buildingHarvest)
    public static class Request extends RequestMessage {
        @MessageField(name = "id", required = true)
        public List<Long> id;
    }
}
