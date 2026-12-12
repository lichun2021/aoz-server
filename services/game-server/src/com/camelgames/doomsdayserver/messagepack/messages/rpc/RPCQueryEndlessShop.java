package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEndlessShopItem;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCQueryEndlessShop {
    @MessageAction(action = RPCAction.queryEndlessShop)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.queryEndlessShop)
    public static class Response extends ResponseMessage {

        @MessageField(name = "tl")
        public Integer timeLeft;

        @MessageField(name = "buys")
        public List<ViewEndlessShopItem> buyItems = Lists.newArrayList();
    }

}
