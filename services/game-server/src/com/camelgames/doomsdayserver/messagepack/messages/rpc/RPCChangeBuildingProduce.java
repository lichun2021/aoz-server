package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCChangeBuildingProduce {

    @MessageAction(action = RPCAction.changeBuildingProduce)
    public static class Request extends RequestMessage {
        @MessageField(name = "id")
        public Long id;
        @MessageField(name = "productionsList")
        public List<Integer> productionsList;
    }

}
