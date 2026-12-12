package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.google.common.collect.Lists;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShopItem;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGetAllianceStoreItems {

    @MessageAction(action = RPCAction.getAllianceStore)
    public static class Request extends RequestMessage {
        @Override
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.getAllianceStore)
    public static class Response extends ResponseMessage {
        @MessageField(name = "items")
        public List<ViewShopItem> items = Lists.newArrayList();
        @MessageField(name = "items2")
        public List<ViewShopItem> items2 = Lists.newArrayList();
        @MessageField(name = "s")
        public Long score;
    }

}
