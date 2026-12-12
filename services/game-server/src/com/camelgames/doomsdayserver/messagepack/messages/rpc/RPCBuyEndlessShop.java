package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEndlessShopItem;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCBuyEndlessShop {
    @MessageAction(action = RPCAction.buyEndlessShop)
    public static class Request extends RequestMessage {
        
        @MessageField(name = "gid")
        public Integer gid;
        
        @MessageField(name = "count")
        public Integer count;
    }

    @MessageAction(action = RPCAction.buyEndlessShop)
    public static class Response extends ResponseMessage {
        
        @MessageField(name = "item")
        public ViewEndlessShopItem item = new ViewEndlessShopItem();
    }

}
