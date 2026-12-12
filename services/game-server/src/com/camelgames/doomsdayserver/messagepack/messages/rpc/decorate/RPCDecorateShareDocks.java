package com.camelgames.doomsdayserver.messagepack.messages.rpc.decorate;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewDecorateBuilding;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCDecorateShareDocks {

    @MessageAction(action = RPCAction.decorateShareDocks)
    public static class Request extends RequestMessage {
        @MessageField(name = "world")
        public Boolean world;
    }

    @MessageAction(action = RPCAction.decorateShareDocks)
    public static class Response extends ResponseMessage {
        @MessageField(name = "view_d_b_list")
        public List<ViewDecorateBuilding> buildings;
    }
}
