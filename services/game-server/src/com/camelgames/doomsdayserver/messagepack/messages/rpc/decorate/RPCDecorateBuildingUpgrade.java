package com.camelgames.doomsdayserver.messagepack.messages.rpc.decorate;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewDecorateBuilding;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCDecorateBuildingUpgrade {
    @MessageAction(action = RPCAction.decorateBuildingUpgrade)
    public static class Request extends RequestMessage {
        @MessageField(name = "id")
        public int id;
    }

    @MessageAction(action = RPCAction.decorateBuildingUpgrade)
    public static class Response extends ResponseMessage {
        @MessageField(name = "b")
        public ViewDecorateBuilding building;
        @MessageField(name = "s_a")
        public Integer silverAchieve;
        @MessageField(name = "g_a")
        public Integer goldAchieve;
    }
}
