package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEndlessOrdnanceShopItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEndlessOrdnanceUserItem;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCQueryEndlessOrdnanceShop {
    @MessageAction(action = RPCAction.queryEndlessOrdnanceShop)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.queryEndlessOrdnanceShop)
    public static class Response extends ResponseMessage {

        @MessageField(name = "r_c")
        public Integer refreshCount;

        @MessageField(name = "l_r_t", comments = "下次刷新时间戳")
        public Integer leftRefreshTime;
        
        @MessageField(name = "shop_items")
        public List<ViewEndlessOrdnanceShopItem> shopItems = Lists.newArrayList();
        
        @MessageField(name = "user_items")
        public List<ViewEndlessOrdnanceUserItem> userItems = Lists.newArrayList();
    }

}
