package com.camelgames.doomsdayserver.messagepack.messages.rpc.decorate;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewDecorateBuilding;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCDecorateUnit {
    @MessageAction(action = RPCAction.decorateUnit)
    public static class Request extends RequestMessage {
        @MessageField(name = "ids")
        public List<Long> ids;
    }

    @MessageAction(action = RPCAction.decorateUnit)
    public static class Response extends ResponseMessage {
        @MessageField(name = "b")
        public List<ViewDecorateBuilding> buildings = Lists.newArrayList();
        @MessageField(name = "u")
        public List<Long> units = Lists.newArrayList();
    }
}
