package com.camelgames.doomsdayserver.messagepack.messages.rpc.decorate;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewDecorateBuilding;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCDecorateBuildingMove {
    @MessageAction(action = RPCAction.decorateBuildingMove)
    public static class Request extends RequestMessage {
        @MessageField(name = "ids")
        public List<Long> ids;
        @MessageField(name = "ox")
        public int offsetX;
        @MessageField(name = "oy")
        public int offsetY;
    }

    @MessageAction(action = RPCAction.decorateBuildingMove)
    public static class Response extends ResponseMessage {
        @MessageField(name = "b")
        public List<ViewDecorateBuilding> buildings = Lists.newArrayList();
    }
}
