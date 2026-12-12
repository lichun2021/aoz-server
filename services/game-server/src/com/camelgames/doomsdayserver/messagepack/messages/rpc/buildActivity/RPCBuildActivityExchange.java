package com.camelgames.doomsdayserver.messagepack.messages.rpc.buildActivity;

import com.camelgames.doomsdayserver.buildActivity.view.ViewBuildActivityShopItem;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCBuildActivityExchange {
    @MessageAction(action = RPCAction.buildActivityExchange)
    public static class Request extends RequestMessage {
        @MessageField(name = "id")
        public int id;
        @MessageField(name = "c")
        public int count;
    }

    @MessageAction(action = RPCAction.buildActivityExchange)
    public static class Response extends ResponseMessage {
        @MessageField(name = "i")
        public ViewBuildActivityShopItem item;
    }
}
